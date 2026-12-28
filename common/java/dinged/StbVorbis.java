package dinged;

import org.lwjgl.stb.STBVorbis;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryUtil;

import javax.sound.sampled.AudioInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

final class StbVorbis {
    static AudioInputStream open(Path path) throws IOException {
        if (Files.size(path) > 16 * 1024 * 1024) throw new IOException("Ogg file exceeds 16 MiB");
        byte[] bytes = Files.readAllBytes(path);
        ByteBuffer data = MemoryUtil.memAlloc(bytes.length);
        try {
            data.put(bytes).flip();
            return decode(data);
        } finally {
            MemoryUtil.memFree(data);
        }
    }

    private static AudioInputStream decode(ByteBuffer data) throws IOException {
        int[] error = new int[1];
        long handle = STBVorbis.stb_vorbis_open_memory(data, error, null);
        if (handle == 0) throw new IOException("Invalid Ogg Vorbis stream (" + error[0] + ")");
        try (STBVorbisInfo info = STBVorbisInfo.malloc()) {
            STBVorbis.stb_vorbis_get_info(handle, info);
            int rate = info.sample_rate();
            int channels = info.channels();
            int frames = STBVorbis.stb_vorbis_stream_length_in_samples(handle);
            if (rate < 1 || rate > 192000 || channels < 1 || channels > 2 || frames <= 0 || frames > rate * 30) {
                throw new IOException("Expected a mono or stereo Vorbis clip up to 30 seconds");
            }
            short[] samples = new short[frames * channels];
            int count = STBVorbis.stb_vorbis_get_samples_short_interleaved(handle, channels, samples);
            if (count <= 0) throw new IOException("Empty Ogg Vorbis stream");
            ByteBuffer pcm = ByteBuffer.allocate(count * channels * 2).order(ByteOrder.LITTLE_ENDIAN);
            pcm.asShortBuffer().put(samples, 0, count * channels);
            return new AudioInputStream(new ByteArrayInputStream(pcm.array()), Audio.pcm(rate, channels), count);
        } finally {
            STBVorbis.stb_vorbis_close(handle);
        }
    }
}
