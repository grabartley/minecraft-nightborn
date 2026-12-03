# ADR 0024: A moment plays from a script in data

## Context

Choosing a side is a moment (FACT-7). Its beats were a fixed list in code: a sound and a puff of particles at set fractions of the camera's length. The oath needed far more than that. The player kneels, a Guild Master draws a sword and touches each shoulder, music runs under it, and the card, a choir and a shower of sparks all land as the player stands. None of that fits a list of sounds, and none of it should be written per ceremony in shared code.

## Decision

**Each moment has a script.** `data/nightborn/nightborn/moment/<moment>.json` is a synced registry entry. It lists beats, and each beat may play a sound, burst particles, start a clip on the subject or the officiant, put an item in the officiant's hand, or light the subject's eyes until the moment ends. A beat is timed by a tick, or by a fraction of the camera's length. The script gives the camera's length, and may give the officiant's stance and the camera's shots.

**The server plays it.** `Moments` runs the beats on the server tick and sends each effect to the subject and to everyone near enough to see the moment. Clips reach players through the same cue a power's clip uses (ADR 0013), and reach a mob through its power clip. Beats on the first tick play as the moment begins, so nothing is missed whichever part of the tick started it.

**A moment has a fixed length.** Every script gives its own camera length, because its clips and music are a fixed length. The server setting for a turning's length is gone, since a turning is now choreographed like the oath.

**An officiant is any mob that can lead.** A mob that implements `MomentOfficiant` is given a place a set distance in front of the subject and held there. The subject is turned to face it and cannot look away. What the script put in its hands is taken back when the moment ends. It cannot be hurt while it leads. If it dies or is removed, the script skips to its `resume_tick`, so the subject finishes alone. If no place around the subject has room and ground for it, the moment plays without it.

**What a moment grants is given when it lands.** The caller passes what to do when the camera hands over to the card. It runs once: then, or sooner if the moment is cut short by the player leaving or the server stopping.

**The camera is framed by shots or circles.** A script with shots is framed by them, each a bearing from the way the subject faces, a pitch, a distance and where to look. A script with none keeps the circling view.

## Consequences

- A data pack can retime, rescore or reframe a ceremony. Scripts are read when the world loads, so a changed script takes effect the next time the world is opened, not on `/reload`. A new moment needs a script, its clips and a card, with no change to `Moments`.
- The turning plays exactly as before. A test reads its script and checks the beats against the old list.
- The oath's rewards, journal and advancement now arrive as the player stands, not when the oath begins.
- A Guild Master no longer breaks off an oath to answer a blow, since nothing can land on him while it plays.
- The script's ticks and the clips' lengths have to agree. A test reads both files and fails if a clip is missing, runs out before the next begins, or the rise does not end on the card.
