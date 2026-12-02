package dev.civic.signalcheck;
import java.util.*;
import org.json.*;
public final class WelcomeSettingsTest {
 static int checks;
 static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Welcome check "+checks);}
 static void hex(byte[] bytes,String expected){check(AmbientProtocol.hex(bytes).replace(" ","").equals(expected));}
 static void invalid(Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException e){rejected=true;}check(rejected);}
 public static void main(String[] args)throws Exception{
  // Fixed vectors traced from MyApplication DEX sendLightSetting, setBleWelcomeMode, sendWelcomeColor.
  hex(AmbientProtocol.welcomeEnabled(true),"FC03180101E2FA");hex(AmbientProtocol.welcomeEnabled(false),"FC03180100E3FA");
  hex(AmbientProtocol.welcomeMode(1),"FC06171101000000D0FA");hex(AmbientProtocol.welcomeMode(4),"FC06171104000000CDFA");
  hex(AmbientProtocol.welcomeColor(0xff0000),"FC061712FF000000D1FA");hex(AmbientProtocol.welcomeColor(0xffffff),"FC061712FFFFFF00D3FA");
  Random random=new Random(20261202);
  for(int i=0;i<1024;i++){
   int color=random.nextInt(0x1000000),r=color>>16,g=(color>>8)&255,b=color&255;
   byte[] packet=AmbientProtocol.welcomeColor(color);
   check(packet.length==10&&(packet[2]&255)==23&&(packet[3]&255)==18&&(packet[4]&255)==r&&(packet[5]&255)==g&&(packet[6]&255)==b&&packet[7]==0&&(packet[8]&255)==(~(47+r+g+b)&255));
  }
  invalid(()->AmbientProtocol.welcomeMode(0));invalid(()->AmbientProtocol.welcomeMode(5));invalid(()->AmbientProtocol.welcomeColor(-1));invalid(()->AmbientProtocol.welcomeColor(0x1000000));
  WelcomeSettings w=new WelcomeSettings();w.enabled=true;w.mode=3;w.color=0x123456;
  WelcomeSettings restored=WelcomeSettings.parse(new JSONObject(w.toJson().toString()));check(restored.enabled&&restored.mode==3&&restored.color==0x123456);
  check(w.commands().size()==3);hex(w.commands().get(2),"FC03180101E2FA");
  JSONObject bad=w.toJson().put("mode",9);check(!WelcomeSettings.fromJson(bad).enabled);check(!WelcomeSettings.fromJson(null).enabled);
  // Normal lighting commands never write the independent controller welcome configuration.
  for(LightingState preset:LightingState.builtIns().values())for(byte[] frame:preset.commands())check((frame[2]&255)!=0x17&&(frame[2]&255)!=0x18);
  System.out.println(checks+" welcome packet, boundary, storage and preset-isolation checks passed");
 }
}
