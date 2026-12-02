package dev.civic.signalcheck;
public final class ReconnectPolicyTest {
 static int checks;
 static void equal(long expected,long actual){checks++;if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
 public static void main(String[] args){
  ReconnectPolicy p=new ReconnectPolicy();equal(-1,p.nextDelay());
  p.resume(false);equal(-1,p.nextDelay());
  p.resume(true);equal(0,p.nextDelay());equal(3000,p.nextDelay());equal(7000,p.nextDelay());equal(15000,p.nextDelay());equal(-1,p.nextDelay());equal(-1,p.nextDelay());
  p.resume(true);equal(0,p.nextDelay());p.suspend();equal(-1,p.nextDelay());
  p.resume(true);equal(0,p.nextDelay());p.disable();equal(-1,p.nextDelay());
  p.resume(true);p.nextDelay();p.connected(true);equal(0,p.nextDelay());
  p.suspend();p.connected(true);equal(-1,p.nextDelay());
  p.resume(false);equal(-1,p.nextDelay());p.resume(true);equal(0,p.nextDelay());
  p.resume(true);equal(0,p.nextDelay());p.enable();equal(3000,p.nextDelay());p.enable();equal(7000,p.nextDelay());equal(15000,p.nextDelay());p.enable();equal(-1,p.nextDelay());
  System.out.println(checks+" retry eligibility/backoff/lifecycle checks passed");
 }
}
