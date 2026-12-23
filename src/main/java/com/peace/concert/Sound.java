package com.peace.concert;

/** Protita music box er nijer sound setting. Gaan cholar somoy o bodlano jay. */
public class Sound {
    public volatile int volume = 100; // 0..200 %
    public volatile int bass = 0;     // -12..12 dB
    public volatile int treble = 0;   // -12..12 dB
    public volatile int range = 32;   // block
    public volatile boolean loop = false;
    public volatile boolean micOn = true;
    public volatile int micVolume = 150; // 0..300 %
}
