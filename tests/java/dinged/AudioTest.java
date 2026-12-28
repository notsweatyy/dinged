package dinged;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AudioTest {
    @Test
    void volumeScalesBothHalvesOfTheWave() {
        ByteBuffer samples = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN);
        samples.putShort((short) 24000).putShort((short) -24000);
        Audio.scale(samples.array(), 4, 25);
        assertEquals(6000, samples.getShort(0));
        assertEquals(-6000, samples.getShort(2));
    }

    @Test
    void builtInChimeRoundTripsThroughWav(@TempDir Path dir) throws Exception {
        Path wav = dir.resolve("ding.wav");
        try (AudioInputStream builtIn = Audio.open(null)) {
            AudioSystem.write(builtIn, AudioFileFormat.Type.WAVE, wav.toFile());
        }
        try (AudioInputStream custom = Audio.open(wav)) {
            assertEquals(22050, custom.getFrameLength());
            assertEquals(16, custom.getFormat().getSampleSizeInBits());
            byte[] bytes = new byte[4096];
            assertEquals(bytes.length, custom.read(bytes));
            assertFalse(java.util.Arrays.equals(bytes, new byte[bytes.length]));
        }
    }
}
