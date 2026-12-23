package com.peace.concert;

import de.maxhenkel.voicechat.api.audiochannel.LocationalAudioChannel;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import de.maxhenkel.voicechat.api.opus.OpusEncoder;

import java.util.List;

/** Ekjon player er mic theke speaker gulay awaj pathay. */
public class MicSession {
    final String boxKey;
    final String signature; // speaker ba range bodlale notun session
    private final Sound box;
    private final Sound gain = new Sound();
    private final Equalizer equalizer = new Equalizer();
    private final OpusDecoder decoder;
    private final OpusEncoder encoder;
    private final List<LocationalAudioChannel> channels;
    private boolean closed;

    MicSession(String boxKey, String signature, Sound box, OpusDecoder decoder, OpusEncoder encoder,
               List<LocationalAudioChannel> channels) {
        this.boxKey = boxKey;
        this.signature = signature;
        this.box = box;
        this.decoder = decoder;
        this.encoder = encoder;
        this.channels = channels;
    }

    synchronized void speak(byte[] opus) {
        if (closed || !box.micOn) return;
        if (opus.length == 0) { // kotha bola shesh
            decoder.resetState();
            encoder.resetState();
            channels.forEach(LocationalAudioChannel::flush);
            return;
        }
        short[] pcm = decoder.decode(opus);
        gain.volume = box.micVolume;
        equalizer.process(pcm, gain);
        byte[] data = encoder.encode(pcm);
        channels.forEach(c -> c.send(data));
    }

    synchronized void close() {
        if (closed) return;
        closed = true;
        channels.forEach(LocationalAudioChannel::flush);
        decoder.close();
        encoder.close();
    }
}
