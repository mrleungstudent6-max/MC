#!/usr/bin/env python3
"""Tests a release jar on a real dedicated server, with a dev client.

dedicated.py <server folder with cmd file> <gradle root> <minecraft> <loader> <port> [takelava jar]
The server folder has the installed server, the release jar in mods/ and its start command in the file "cmd".
"""
import os, re, shutil, signal, socket, struct, subprocess, sys, time

folder, root, mc, loader, port = sys.argv[1:6]
takelava = (sys.argv[6:] + [None])[0]
for mods in (f'{folder}/mods', f'{root}/versions/{mc}/{loader}/run/mods'):
    os.makedirs(mods, exist_ok=True)
    if os.path.exists(f'{mods}/takelava.jar'): os.remove(f'{mods}/takelava.jar')
    if takelava: shutil.copy(takelava, f'{mods}/takelava.jar')
port = int(port)
shutil.rmtree(f'{folder}/world', ignore_errors=True)  # old players would still know old recipes
open(f'{folder}/eula.txt', 'w').write('eula=true\n')
open(f'{folder}/server.properties', 'w').write(f'''online-mode=false
white-list=false
enforce-whitelist=false
level-type=minecraft\\:flat
server-port={port}
enable-rcon=true
rcon.port={port + 1}
rcon.password=test
gamemode=creative
difficulty=normal
view-distance=3
simulation-distance=3
''')


def fail(text):
    raise SystemExit(f'{mc} {loader} L3 FAILED: {text}')


class Rcon:
    def __init__(self):
        self.s = socket.create_connection(('127.0.0.1', port + 1), 30)
        self.send(3, 'test')

    def send(self, kind, text):
        data = struct.pack('<ii', 1, kind) + text.encode() + b'\0\0'
        self.s.sendall(struct.pack('<i', len(data)) + data)
        return self.read(struct.unpack('<i', self.read(4))[0])[8:-2].decode('utf8', 'replace')

    def read(self, n):
        out = b''
        while len(out) < n:
            part = self.s.recv(n - len(out))
            if not part: fail('RCON closed')
            out += part
        return out

    def __call__(self, command):
        return self.send(2, command)


def text(path):
    return open(path, errors='replace').read() if os.path.exists(path) else ''


def wait(what, condition, seconds):
    end = time.time() + seconds
    while time.time() < end:
        if server.poll() is not None: fail(f'server stopped while waiting for {what}')
        if client and client.poll() is not None and 'SMOKE OK' not in text(clog): fail(f'client stopped while waiting for {what}')
        if condition(): return
        time.sleep(0.3)
    fail(f'timeout: {what}')


client = None
slog, clog = f'{folder}/server.log', f'{folder}/client.log'
server = subprocess.Popen(open(f'{folder}/cmd').read().split(), cwd=folder, stdin=subprocess.PIPE, stdout=open(slog, 'w'), stderr=subprocess.STDOUT, start_new_session=True)
try:
    wait('server start', lambda: 'RCON running' in text(slog), 150)
    rcon = Rcon()
    client = subprocess.Popen(['xvfb-run', '-a', './gradlew', f':{mc}:{loader}:runClient', f'-Pmc={mc}', f'-Ploader={loader}', '-Psmoke'], cwd=root,
                              env={**os.environ, 'GAMEDISCS_SERVER': f'127.0.0.1:{port}'}, stdout=open(clog, 'w'), stderr=subprocess.STDOUT, start_new_session=True)
    joined = lambda: re.findall(r'(\w+) joined the game', text(slog))
    wait('join', joined, 240)
    p = joined()[0]
    discs = ['flappy_bird', 'slime', 'blocktris', 'tnt_sweeper', 'pong', 'froggie', 'rabbit']
    for i, item in enumerate(['gaming_console'] + ['game_disc_' + d for d in discs]):
        rcon(f'item replace entity {p} hotbar.{i} with gamediscs:{item}')
    wait('games in the main hand', lambda: 'SMOKE REMOTE MAINHAND' in text(clog), 150)
    saved = rcon(f'data get entity {p} SelectedItem')
    for i, game in enumerate(['FlappyBird', 'Slime', 'Blocktris', 'TntSweeper', 'Pong', 'Froggie', 'Rabbit']):
        if not re.search(rf'{game}Game: {10 + i}\b', saved): fail(f'{game} score is not saved on the server: {saved}')
    rcon(f'item replace entity {p} weapon.mainhand with air')
    rcon(f'item replace entity {p} weapon.offhand with gamediscs:gaming_console')
    wait('game in the offhand', lambda: 'SMOKE REMOTE OFFHAND' in text(clog), 60)

    count = lambda what: int((re.search(r'(\d+)', rcon(f'clear {p} {what} 0').replace(p, '')) or [0, 0])[1])
    saved = rcon(f'data get entity {p} equipment.offhand')
    if 'FlappyBirdGame: 99' not in saved: fail(f'offhand score is not saved on the server: {saved}')

    # The score must survive a disconnect
    rcon(f'kick {p}')
    wait('reconnect', lambda: 'SMOKE REMOTE RECONNECTED' in text(clog), 90)

    found = 0
    for _ in range(400):
        rcon(f'clear {p}')
        rcon(f'execute at {p} run loot give {p} loot minecraft:chests/simple_dungeon')
        found += count('#gamediscs:game_discs')
    if not 85 <= found <= 155: fail(f'{found} discs in 400 chests')
    rcon(f'execute at {p} run summon minecraft:skeleton ~ ~5 ~ {{NoAI:1b,Tags:["gd"]}}')
    for mob, disc in {'bee': 'flappy_bird', 'slime': 'slime', 'frog': 'froggie', 'rabbit': 'rabbit'}.items():
        for killer, expected in (('@e[tag=gd,limit=1]', 1), (p, 0)):
            rcon(f'clear {p}')
            rcon(f'execute at {p} run summon minecraft:{mob} ~ ~8 ~ {{NoAI:1b,Tags:["victim"]}}')
            time.sleep(0.2)
            answer = rcon(f'execute as {killer} at @s run loot give {p} kill @e[tag=victim,limit=1]')
            if 'Dropped' not in answer and expected: fail(f'loot command of {mob}: {answer}')
            got = count(f'gamediscs:game_disc_{disc}')
            if got != expected: fail(f'{mob} killed by {killer} dropped {got} discs, expected {expected}')
            rcon('kill @e[tag=victim]')
    # The recipes only exist with takelava. A crafter makes every item on the real server.
    g, m, t = 'gamediscs:', 'minecraft:', 'takelava:'
    R, L, T, C, Q, B = m + 'redstone', m + 'glowstone_dust', m + 'redstone_torch', m + 'comparator', m + 'quartz', m + 'oak_button'
    N, S, M = t + 'platinum_nugget', t + 'silicon_crystal', t + 'strongmetal'
    recipes = {
        'battery': [Q, 0, 0, R, 0, 0, t + 'strong_copper', 0, 0],
        'control_pad': [B, B, B, B, Q, B, B, B, B],
        'display': [R, L, R, L, m + 'glass_pane', L, R, L, R],
        'processor': [N, N, N, N, S, N, N, N, N],
        'redstone_circuit': [T, R, T, R, C, R, T, R, T],
        'gaming_console': [M, g + 'display', M, g + 'redstone_circuit', g + 'processor', g + 'redstone_circuit', g + 'battery', g + 'control_pad', g + 'battery'],
    }
    old = {'gaming_console': {M: m + 'iron_ingot'}, 'battery': {t + 'strong_copper': m + 'copper_ingot'}, 'processor': {N: C, S: C}}

    def crafts(result, items):
        rcon('kill @e[type=item]')
        slots = ','.join(f'{{Slot:{i}b,id:"{item}",count:1}}' for i, item in enumerate(items) if item)
        rcon(f'execute at {p} run setblock ~3 ~2 ~ crafter[orientation=up_north]{{Items:[{slots}]}}')
        rcon(f'execute at {p} run setblock ~3 ~1 ~ redstone_block')
        time.sleep(0.8)
        made = 'passed' in rcon(f'execute if entity @e[type=item,nbt={{Item:{{id:"gamediscs:{result}"}}}}]')
        rcon(f'execute at {p} run setblock ~3 ~1 ~ air')
        rcon(f'execute at {p} run setblock ~3 ~2 ~ air')
        return made

    if crafts('stick', [m + 'oak_planks', 0, 0, m + 'oak_planks', 0, 0, 0, 0, 0]) or 'passed' not in rcon('execute if entity @e[type=item,nbt={Item:{id:"minecraft:stick"}}]'):
        fail('the crafter of the test does not work')
    for recipe, items in recipes.items():
        rcon(f'recipe take {p} gamediscs:{recipe}')
        answer = rcon(f'recipe give {p} gamediscs:{recipe}')
        if ('Unlocked' in answer) != bool(takelava): fail(f'recipe {recipe}: {answer}')
        if takelava and not crafts(recipe, items): fail(f'{recipe} can not be crafted')
        without = [old.get(recipe, {}).get(i, i) for i in items]
        if (without != items or not takelava) and crafts(recipe, without): fail(f'{recipe} can be crafted with the old recipe')
    rcon(f'item replace entity {p} hotbar.0 with gamediscs:gaming_console')
    if count('gamediscs:gaming_console') != 1: fail('no console by command')

    rcon(f'kick {p}')
    wait('end of the client', lambda: 'SMOKE OK' in text(clog), 60)
    bad = [l for l in text(slog).split('\n') if 'gamediscs' in l and re.search('ERROR|Could not|[Pp]arse|Failed', l)]
    if bad: fail(bad[0])
    print(f'{mc} {loader} L3 PASS {'with' if takelava else 'without'} takelava ({found} discs in 400 chests)')
finally:
    for process in (client, server):
        if process and process.poll() is None:
            os.killpg(process.pid, signal.SIGTERM)
            try: process.wait(20)
            except subprocess.TimeoutExpired: os.killpg(process.pid, signal.SIGKILL)
