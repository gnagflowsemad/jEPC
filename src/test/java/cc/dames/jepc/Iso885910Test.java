package cc.dames.jepc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Iso885910Test {

    @Test
    void allBytesRoundTripTest() {
        byte[] all = new byte[256];
        for (int i = 0; i < all.length; i++) {
            all[i] = (byte) i;
        }

        String decoded = new String(all, Iso885910.INSTANCE);

        assertEquals(256, decoded.chars().distinct().count());
        assertArrayEquals(all, decoded.getBytes(Iso885910.INSTANCE));
    }

    @Test
    void mappingTest() {
        // A, a-ogonek, horizontal bar, kra and umlaut at their positions in the code table
        byte[] bytes = {0x41, (byte) 0xA1, (byte) 0xB1, (byte) 0xBD, (byte) 0xFF, (byte) 0xF6};

        assertArrayEquals(bytes, "AĄą―ĸö".getBytes(Iso885910.INSTANCE));
        assertEquals("AĄą―ĸö", new String(bytes, Iso885910.INSTANCE));
    }

    @Test
    void notEncodableTest() {
        assertFalse(Iso885910.INSTANCE.newEncoder().canEncode("€"));
        assertFalse(Iso885910.INSTANCE.newEncoder().canEncode("😀"));
        assertFalse(Iso885910.INSTANCE.newEncoder().canEncode("\uD83D"));
        assertArrayEquals(new byte[]{'a', '?', 'b'}, "a😀b".getBytes(Iso885910.INSTANCE));
    }
}
