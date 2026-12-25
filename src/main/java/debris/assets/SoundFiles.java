package debris.assets;

import com.jcraft.jogg.Packet;
import com.jcraft.jogg.Page;
import com.jcraft.jogg.StreamState;
import com.jcraft.jogg.SyncState;
import com.jcraft.jorbis.Block;
import com.jcraft.jorbis.Comment;
import com.jcraft.jorbis.DspState;
import com.jcraft.jorbis.Info;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Finds and opens the game's sounds. They are asked for as {@code .wav}; most are Ogg Vorbis, a tenth of the size.
 * The sounds of some cubes may not be passed on with the game: those borrow the one of a related cube.
 */
public final class SoundFiles {
    private static final int CHUNK = 8192;

    private static final String AMBIENT = "audio/cube/ambient/";
    private static final Map<String, String> BORROWED = new HashMap<>();

    static {
        borrow("dirt", "gravel", "rock", "cobblestone", "kidneystone");
        borrow("worm", "stone");
        borrow("coal_pile", "boulder");
        borrow("blubber", "water", "water_portal", "diver");
        borrow("blood_stalk", "bubble", "acid");
        borrow("slime", "mercury", "mystery_vile");
        borrow("sooch", "ooze");
        borrow("hospital", "engine_liquid");
        borrow("pocket_dimension", "dual_teleporter", "riftstone");
        borrow("hypercube", "forcefield", "force_projector");
        borrow("hexagon", "pseudocube", "detector_player");
        borrow("cosmic_ray", "particle");
        borrow("space", "tutorial_cube");
        borrow("soul", "phylactery");
        borrow("maw", "shadow");
        borrow("powered_gate", "railing");
        borrow("shell", "anchor");
        borrow("toy_broken", "wheel");
        borrow("mine", "warning_system");
        BORROWED.put("audio/cube/created/ordeal_default", "audio/cube/created/unique_default");
    }

    private SoundFiles() {}

    private static void borrow(String from, String... cubes) {
        for(String cube : cubes) {BORROWED.put(AMBIENT+cube, AMBIENT+from);}
    }

    /** The file behind a {@code .wav} name, or that name if there is none. */
    static String locate(String link) {
        if(!link.endsWith(".wav")) {return link;}
        String name = link.substring(0, link.length()-4);
        name = BORROWED.getOrDefault(name, name);
        return SoundFiles.class.getResource(name+".ogg") != null ? name+".ogg" : name+".wav";
    }

    static AudioInputStream open(InputStream in) throws IOException, UnsupportedAudioFileException {
        in.mark(4);
        byte[] magic = in.readNBytes(4);
        in.reset();
        if(magic.length == 4 && magic[0] == 'O' && magic[1] == 'g' && magic[2] == 'g' && magic[3] == 'S') {
            try(in) {
                return decode(in);
            }
        }
        return AudioSystem.getAudioInputStream(in);
    }

    static AudioInputStream decode(InputStream in) throws IOException {
        SyncState sync = new SyncState();
        StreamState stream = new StreamState();
        Info info = new Info();
        Comment comment = new Comment();
        Page page = new Page();
        Packet packet = new Packet();
        DspState dsp = new DspState();
        Block block = new Block(dsp);
        ByteArrayOutputStream pcm = new ByteArrayOutputStream(1 << 20);
        sync.init();
        info.init();
        comment.init();

        int headers = 0;
        long length = -1;
        boolean started = false;
        while (true) {
            int got = sync.pageout(page);
            if (got == 0) {
                int at = sync.buffer(CHUNK);
                int read = in.read(sync.data, at, CHUNK);
                if (read <= 0) {
                    break;
                }
                sync.wrote(read);
                continue;
            }
            if (got < 0) {
                throw new IOException("damaged Ogg data");
            }
            if (!started) {
                stream.init(page.serialno());
                started = true;
            }
            stream.pagein(page);
            if (page.eos() != 0) {
                length = page.granulepos();
            }
            while (stream.packetout(packet) == 1) {
                if (headers < 3) {
                    if (info.synthesis_headerin(comment, packet) < 0) {
                        throw new IOException("not a Vorbis stream");
                    }
                    if (++headers == 3) {
                        dsp.synthesis_init(info);
                        block.init(dsp);
                    }
                    continue;
                }
                if (block.synthesis(packet) == 0) {
                    dsp.synthesis_blockin(block);
                }
                drain(dsp, info, pcm);
            }
        }
        if (headers < 3) {
            throw new IOException("no Vorbis stream");
        }
        byte[] bytes = pcm.toByteArray();
        int frame = 2 * info.channels;
        long frames = bytes.length / frame;
        if (length >= 0) {
            frames = Math.min(frames, length); // the last block is longer than the sound
        }
        AudioFormat format = new AudioFormat(info.rate, 16, info.channels, true, false);
        return new AudioInputStream(new ByteArrayInputStream(bytes, 0, (int) (frames * frame)),
                format, frames);
    }

    private static void drain(DspState dsp, Info info, ByteArrayOutputStream pcm) {
        float[][][] samples = new float[1][][];
        int[] offset = new int[info.channels];
        int count;
        while ((count = dsp.synthesis_pcmout(samples, offset)) > 0) {
            byte[] out = new byte[count * 2 * info.channels];
            int at = 0;
            for (int i = 0; i < count; i++) {
                for (int channel = 0; channel < info.channels; channel++) {
                    int value = Math.round(samples[0][channel][offset[channel] + i] * 32767f);
                    value = Math.max(-32768, Math.min(32767, value));
                    out[at++] = (byte) value;
                    out[at++] = (byte) (value >> 8);
                }
            }
            pcm.write(out, 0, out.length);
            dsp.synthesis_read(count);
        }
    }
}
