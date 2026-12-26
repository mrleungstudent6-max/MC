package cw

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.provider.MapProperty
import org.gradle.api.tasks.*
import javax.inject.Inject

/**
 * Tiny source preprocessor. Directives (each on its own line):
 *   //#if MC >= 12111        //#if FABRIC        //#if MC < 260200 && !FORGE
 *   //#elseif ...   //#else   //#endif
 * Skipped lines become blank, so line numbers in compiler errors match the original source.
 */
@CacheableTask
abstract class Preprocess extends DefaultTask {
    @InputFiles @PathSensitive(PathSensitivity.RELATIVE)
    abstract ConfigurableFileCollection getSources()

    @Input abstract MapProperty<String, Integer> getSymbols()
    /** Plain text replacements applied to every kept line. */
    @Input abstract MapProperty<String, String> getReplacements()
    @OutputDirectory abstract DirectoryProperty getOutput()
    @Inject abstract FileSystemOperations getFs()

    @TaskAction
    void run() {
        def out = output.get().asFile
        fs.delete { it.delete(out) }
        out.mkdirs()
        def sym = symbols.get(), rep = replacements.get()
        sources.asFileTree.visit { d ->
            if (d.directory) return
            def text = process(d.file, sym, rep)
            if (text.trim().isEmpty()) return
            def f = new File(out, d.relativePath.pathString)
            f.parentFile.mkdirs()
            f.setText(text, 'UTF-8')
        }
    }

    static String process(File file, Map<String, Integer> sym, Map<String, String> rep) {
        def sb = new StringBuilder()
        // each frame: [parentActive, anyBranchTaken, active]
        def stack = new ArrayDeque<boolean[]>()
        boolean active = true
        file.readLines('UTF-8').eachWithIndex { line, i ->
            def t = line.trim()
            try {
                if (t.startsWith('//#if ')) {
                    boolean c = eval(t.substring(6), sym)
                    stack.push([active, c, active && c] as boolean[])
                    active = active && c
                    line = ''
                } else if (t.startsWith('//#elseif ')) {
                    def f = stack.peek()
                    boolean c = !f[1] && eval(t.substring(10), sym)
                    f[1] |= c; active = f[0] && c
                    line = ''
                } else if (t == '//#else') {
                    def f = stack.peek()
                    active = f[0] && !f[1]; f[1] = true
                    line = ''
                } else if (t == '//#endif') {
                    active = stack.pop()[0]
                    line = ''
                } else if (t.startsWith('//#')) {
                    throw new IllegalArgumentException("unknown directive")
                }
            } catch (Exception e) {
                throw new GradleException("$file:${i + 1}: bad directive '$t'", e)
            }
            if (active) { rep.each { k, v -> line = line.replace(k, v) } } else line = ''
            sb.append(line).append('\n')
        }
        if (!stack.isEmpty()) throw new GradleException("$file: missing //#endif")
        return sb.toString()
    }

    static boolean eval(String expr, Map<String, Integer> sym) {
        expr.split(/\|\|/).any { or ->
            or.split(/&&/).every { a ->
                a = a.trim()
                def m = a =~ /^(\w+)\s*(>=|<=|==|!=|<|>)\s*(\d+)$/
                if (m) {
                    int l = value(m.group(1), sym), r = m.group(3) as int
                    switch (m.group(2)) {
                        case '>=': return l >= r
                        case '<=': return l <= r
                        case '==': return l == r
                        case '!=': return l != r
                        case '<': return l < r
                        default: return l > r
                    }
                }
                a.startsWith('!') ? value(a.substring(1).trim(), sym) == 0 : value(a, sym) != 0
            }
        }
    }

    static int value(String name, Map<String, Integer> sym) {
        if (!sym.containsKey(name)) throw new IllegalArgumentException("unknown symbol $name")
        sym[name]
    }
}
