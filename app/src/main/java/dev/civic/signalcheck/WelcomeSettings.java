package dev.civic.signalcheck;

import java.util.*;
import org.json.*;

/** Separate controller configuration: never included in ordinary looks or replayed on reconnect. */
public final class WelcomeSettings {
    public boolean enabled=false;
    public int mode=1,color=0x28d9e8;
    public JSONObject toJson(){try{return new JSONObject().put("enabled",enabled).put("mode",mode).put("color",color);}catch(JSONException e){throw new IllegalStateException(e);}}
    public static WelcomeSettings parse(JSONObject json)throws JSONException{
        WelcomeSettings s=new WelcomeSettings();s.enabled=json.getBoolean("enabled");s.mode=json.getInt("mode");s.color=json.getInt("color");s.commands();return s;
    }
    public static WelcomeSettings fromJson(JSONObject json){if(json==null)return new WelcomeSettings();try{return parse(json);}catch(JSONException|IllegalArgumentException e){return new WelcomeSettings();}}
    public List<byte[]> commands(){return Arrays.asList(AmbientProtocol.welcomeMode(mode),AmbientProtocol.welcomeColor(color),AmbientProtocol.welcomeEnabled(enabled));}
}
