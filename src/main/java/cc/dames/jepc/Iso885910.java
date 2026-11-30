package cc.dames.jepc;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.*;

/**
 * ISO 8859-10 (Latin-6), character set 7 of EPC069-12. The JDK does not provide it.
 * <p>
 * The charset is not registered with {@link Charset#forName(String)}. Use {@link #INSTANCE}
 * to turn a payload generated with character set 7 into bytes:
 * <pre>{@code byte[] bytes = payload.getBytes(Iso885910.INSTANCE);}</pre>
 */
public final class Iso885910 extends Charset {

    public static final Charset INSTANCE = new Iso885910();

    // code points of the bytes 0xA0..0xFF; 0x00..0x9F map 1:1
    private static final String HIGH =
            " ĄĒĢĪĨĶ§ĻĐŠŦŽ­ŪŊ" +
            "°ąēģīĩķ·ļđšŧž―ūŋ" +
            "ĀÁÂÃÄÅÆĮČÉĘËĖÍÎÏ" +
            "ÐŅŌÓÔÕÖŨØŲÚÛÜÝÞß" +
            "āáâãäåæįčéęëėíîï" +
            "ðņōóôõöũøųúûüýþĸ";

    private Iso885910() {
        super("ISO-8859-10", null);
    }

    @Override
    public boolean contains(Charset cs) {
        return cs.name().equals(name()) || cs.name().equals("US-ASCII");
    }

    @Override
    public CharsetEncoder newEncoder() {
        return new CharsetEncoder(this, 1, 1) {
            @Override
            protected CoderResult encodeLoop(CharBuffer in, ByteBuffer out) {
                while (in.hasRemaining()) {
                    char c = in.get(in.position());
                    int b = c < 0xA0 ? c : HIGH.indexOf(c) < 0 ? -1 : 0xA0 + HIGH.indexOf(c);
                    if (b < 0) {
                        if (!Character.isSurrogate(c)) return CoderResult.unmappableForLength(1);
                        if (Character.isLowSurrogate(c)) return CoderResult.malformedForLength(1);
                        if (in.remaining() < 2) return CoderResult.UNDERFLOW;
                        return Character.isLowSurrogate(in.get(in.position() + 1))
                                ? CoderResult.unmappableForLength(2) : CoderResult.malformedForLength(1);
                    }
                    if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                    out.put((byte) b);
                    in.position(in.position() + 1);
                }
                return CoderResult.UNDERFLOW;
            }
        };
    }

    @Override
    public CharsetDecoder newDecoder() {
        return new CharsetDecoder(this, 1, 1) {
            @Override
            protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
                while (in.hasRemaining()) {
                    if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                    int b = in.get() & 0xFF;
                    out.put(b < 0xA0 ? (char) b : HIGH.charAt(b - 0xA0));
                }
                return CoderResult.UNDERFLOW;
            }
        };
    }
}
