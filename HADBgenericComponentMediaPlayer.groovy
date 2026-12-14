/*

Copyright 2024

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.

-------------------------------------------

Change history:

2.11 - Yves Mercier - Initial version
2.12 - Yves Mercier - Add input source
2.15 - Yves Mercier - Separate indexed source list from supported inputs
2.16 - Yves Mercier - compensate for restrictions imposed by ezdashboard
2.31 - Yves Mercier - Add TTS
2.32 - Yves mercier - Fix values for shuffle and repeat
2.34 - Yves Mercier - Passes unknown state to healthStatus

*/

metadata
{
    definition(name: "HADB Generic Component Media Player", namespace: "community", author: "community", importUrl: "https://raw.githubusercontent.com/ymerj/HE-HA-control/main/HADBgenericComponentMediaPlayer.groovy")
    {
        capability "Actuator"
        capability "Switch"
        capability "MusicPlayer"
        capability "AudioVolume"
        capability "MediaInputSource"
        capability "Refresh"
        capability "Health Check"
        capability "Speech Synthesis"

        command "playTrack", [[ name: "trackUri*", type: "STRING", description: "Media Content" ], [ name: "mediaType*", type: "ENUM", constraints: [ "music", "tvshow", "movie", "video", "episode", "channel", "playlist", "image", "url", "game", "app" ], description: "Media Type" ]]
        command "shuffle", [[ name: "shuffleValue*", type: "ENUM", defaultValue: "false", constraints: [ "true", "false" ], description: "Shuffle ?" ]]
        command "repeat", [[ name: "repeatValue*", type: "ENUM", defaultValue: "false", constraints: ["off", "all", "one"], description: "Repeat ?" ]]
        command "playTextAndRestore", [[ name: "ttp", type: "STRING", description: "text to play"], [name: "vol", type: "NUMBER", description: "volume"]]
    }
    preferences {
        input name: "txtEnable", type: "bool", title: "Enable descriptionText logging", defaultValue: true
        input name: "engine", type:"string", title: "HA TTS engine", required: true, defaultValue: "tts.google_translate_en_com"
    }
    attribute "healthStatus", "enum", ["offline", "online", "unknown"]
    attribute "shuffle", "bool"
    attribute "repeat", "enum", ["off", "all", "one"]
    attribute "mediaType", "string"
    attribute "duration", "number"
    attribute "position", "number"
    attribute "sourceList", "string"
    attribute "rawStatus", "string"
   // attribute "appName", "string"
   // attribute "appID", "string"
    attribute "rawState", "string"
}

void updated() {
    log.info "Updated..."
    log.warn "description logging is: ${txtEnable == true}"
}

void installed() {
    log.info "Installed..."
    device.updateSetting("txtEnable",[type:"bool",value:true])
    refresh()
}

void parse(String description) { log.warn "parse(String description) not implemented" }

void parse(List<Map> description) {
    description.each {
        if (it.name in ["status", "rawStatus", "healthStatus", "switch", "volume", "mute", "mediaInputSource", "supportedInputs", "sourceList", "trackData", "mediaType", "duration", "position", "trackDescription", "rawState"]) {
            if (txtEnable) log.info it.descriptionText
            sendEvent(it)
        }
    }
}

void refresh() {
    parent?.componentRefresh(this.device)
}

void on() {
    parent?.componentOn(this.device)
}

void off() {
    parent?.componentOff(this.device)
}

void mute() {
    parent?.componentMute(this.device)
}

void unmute() {
    parent?.componentUnmute(this.device)
}

void volumeUp() {
    parent?.componentVolumeUp(this.device)
}

void volumeDown() {
    parent?.componentVolumeDown(this.device)
}

void setVolume(volume) {
    parent?.componentSetVolume(this.device, volume)
}

void setLevel(level) {
    parent?.componentSetVolume(this.device, level)
}

void setInputSource(source) {
    parent?.componentSetInputSource(this.device, source)
}

void pause() {
    parent?.componentPauseMedia(this.device)
}

void play() {
    parent?.componentPlay(this.device)
}

void stop() {
    parent?.componentStopMedia(this.device)
}

void playText(text) {
    // parent?.componentPlayText(this.device, text)
    log.warn "playText is not implemented"
}

void playTextAndRestore (ttp, vol) {
    // parent?.componentPlayTextAndRestore(this.device, ttp, vol)
    log.warn "playTextAndRestore is not implemented"
}

void playTrack(trackUri) {
    parent?.componentPlayTrack(this.device, "music", trackUri)
    if (txtEnable) log.info "media type set to music for default playTrack command"
}

void playTrack(trackUri, mediaType) {
    parent?.componentPlayTrack(this.device, mediaType, trackUri)
}

void previousTrack() {
    parent?.componentPreviousTrack(this.device)
}

void nextTrack() {
    parent?.componentNextTrack(this.device)
}

void restoreTrack(trackUri) {
    // parent?.componentRestoreTrack(this.device, trackUri)
    log.warn "restoreTrack is not implemented"
}

void resumeTrack(trackUri) {
    // parent?.componentResumeTrack(this.device, trackUri)
    log.warn "resumeTrack is not implemented"
}

void setTrack(trackUri) {
    // parent?.componentSetTrack(this.device, trackUri)
    log.warn "setTrack is not implemented"
}

void shuffle(shuffleValue) {
    parent?.componentShuffle(this.device, shuffleValue)
}

void repeat(repeatValue) {
    parent?.componentRepeat(this.device, repeatValue)
}

void speak(message, volume = null, voice = null)
    {
    if (volume) setVolume(volume)
    parent?.componentSpeak(this.device, message, engine)
    }

void ping() {
    refresh()
}
