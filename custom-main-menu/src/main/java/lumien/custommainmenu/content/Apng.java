package lumien.custommainmenu.content;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;

/** Reads animated PNG files: every frame is turned into a normal PNG, decoded and drawn onto the previous one. */
final class Apng {
	private static final long SIGNATURE = 0x89504E470D0A1A0AL;
	private static final int DISPOSE_BACKGROUND = 1;
	private static final int DISPOSE_PREVIOUS = 2;
	private static final int BLEND_SOURCE = 0;

	private Apng() {}

	static final class Frame {
		final BufferedImage image;
		final int durationMs;

		Frame(BufferedImage image, int durationMs) {
			this.image = image;
			this.durationMs = durationMs;
		}
	}

	static List<Frame> read(byte[] file) throws IOException {
		ByteBuffer in = ByteBuffer.wrap(file);
		if (file.length < 8 || in.getLong() != SIGNATURE) throw new IOException("Not a PNG file");
		byte[] header = null;
		ByteArrayOutputStream shared = new ByteArrayOutputStream(); // palette etc., needed by every frame
		ByteArrayOutputStream data = new ByteArrayOutputStream();
		ByteBuffer control = null;
		BufferedImage canvas = null;
		List<Frame> frames = new ArrayList<>();
		while (in.remaining() >= 12) {
			int length = in.getInt();
			byte[] name = new byte[4];
			in.get(name);
			if (length < 0 || length > in.remaining() - 4) throw new IOException("Damaged PNG file");
			byte[] content = new byte[length];
			in.get(content);
			in.getInt(); // checksum
			String type = new String(name, StandardCharsets.US_ASCII);
			switch (type) {
				case "IHDR":
					header = content;
					ByteBuffer size = ByteBuffer.wrap(content);
					canvas = new BufferedImage(size.getInt(), size.getInt(), BufferedImage.TYPE_INT_ARGB);
					break;
				case "fcTL":
					addFrame(frames, canvas, header, shared, data, control);
					control = ByteBuffer.wrap(content);
					break;
				case "IDAT":
					data.write(content);
					break;
				case "fdAT":
					data.write(content, 4, content.length - 4); // starts with a sequence number
					break;
				case "acTL":
				case "IEND":
					break;
				default:
					if (data.size() == 0 && frames.isEmpty()) writeChunk(shared, type, content);
			}
		}
		addFrame(frames, canvas, header, shared, data, control);
		if (frames.isEmpty()) {
			// Not animated
			BufferedImage image = ImageIO.read(new ByteArrayInputStream(file));
			if (image == null) throw new IOException("Not a PNG file");
			frames.add(new Frame(image, 1000));
		}
		return frames;
	}

	/** Finishes the frame described by {@code control}. Data before the first control chunk is only a fallback image. */
	private static void addFrame(List<Frame> frames, BufferedImage canvas, byte[] header, ByteArrayOutputStream shared,
			ByteArrayOutputStream data, ByteBuffer control) throws IOException {
		if (control == null || data.size() == 0) {
			data.reset();
			return;
		}
		int width = control.getInt(4);
		int height = control.getInt(8);
		int x = control.getInt(12);
		int y = control.getInt(16);
		int numerator = control.getShort(20) & 0xFFFF;
		int denominator = control.getShort(22) & 0xFFFF;
		int dispose = control.get(24);
		int blend = control.get(25);

		ByteBuffer frameHeader = ByteBuffer.wrap(header.clone());
		frameHeader.putInt(0, width).putInt(4, height);
		ByteArrayOutputStream png = new ByteArrayOutputStream();
		new DataOutputStream(png).writeLong(SIGNATURE);
		writeChunk(png, "IHDR", frameHeader.array());
		shared.writeTo(png);
		writeChunk(png, "IDAT", data.toByteArray());
		writeChunk(png, "IEND", new byte[0]);
		data.reset();
		BufferedImage part = ImageIO.read(new ByteArrayInputStream(png.toByteArray()));

		BufferedImage before = copy(canvas);
		Graphics2D graphics = canvas.createGraphics();
		graphics.setComposite(blend == BLEND_SOURCE ? AlphaComposite.Src : AlphaComposite.SrcOver);
		graphics.drawImage(part, x, y, null);
		frames.add(new Frame(copy(canvas), Math.max(10, numerator * 1000 / (denominator == 0 ? 100 : denominator))));
		if (dispose == DISPOSE_BACKGROUND || dispose == DISPOSE_PREVIOUS && frames.size() == 1) {
			graphics.setComposite(AlphaComposite.Clear);
			graphics.fillRect(x, y, width, height);
		} else if (dispose == DISPOSE_PREVIOUS) {
			graphics.setComposite(AlphaComposite.Src);
			graphics.drawImage(before, 0, 0, null);
		}
		graphics.dispose();
	}

	private static BufferedImage copy(BufferedImage image) {
		BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		image.copyData(copy.getRaster());
		return copy;
	}

	private static void writeChunk(ByteArrayOutputStream out, String type, byte[] content) throws IOException {
		byte[] name = type.getBytes(StandardCharsets.US_ASCII);
		CRC32 checksum = new CRC32();
		checksum.update(name);
		checksum.update(content);
		DataOutputStream data = new DataOutputStream(out);
		data.writeInt(content.length);
		data.write(name);
		data.write(content);
		data.writeInt((int) checksum.getValue());
	}
}
