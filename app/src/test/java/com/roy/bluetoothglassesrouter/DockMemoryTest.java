package com.roy.bluetoothglassesrouter;
import org.junit.Test; import static org.junit.Assert.*; import java.util.*;

/**
 * Accepted-behavior coverage for the remaining DockMemory role: the display-attach
 * trigger (first no-display -> display transition) plus honest display diagnostics.
 * The former pre-attach evidence/TTL/cooldown behaviors were retired with the
 * Remember/Restore path and their tests removed (see the cleanup report).
 */
public class DockMemoryTest {
 private DockMemory.Inventory inventory(int... awake){
  DockMemory.Inventory i=new DockMemory.Inventory();
  i.add(0,true,2,true,false);
  i.add(99,true,2,true,true);
  i.add(98,true,2,false,false);
  i.add(97,false,2,true,false);
  for(int id:awake)i.add(id,true,2,true,false);
  return i;
 }
 @Test public void privateDisplayCannotMaskAttachDetachOrRedock(){
  DockMemory m=new DockMemory(inventory().ids);
  assertFalse(m.docked());
  assertTrue(m.displays(inventory(708).ids,100));
  assertEquals(708,m.pin());
  assertFalse(m.displays(inventory().ids,10100));
  assertFalse(m.docked());
  assertTrue(m.displays(inventory(711).ids,20100));
  assertEquals(711,m.pin());
 }
 @Test public void startupAndSettleNeverPickFirstOrRedirect(){
  assertEquals(-1,new DockMemory(inventory(708,711).ids).pin());
  DockMemory m=new DockMemory(inventory(708).ids);
  int target=m.pin();
  assertTrue(inventory(708).ready(target));
  assertFalse(inventory(711).ready(target));
  assertFalse(inventory(711,708).ready(target));
  assertFalse(inventory(708,711).ready(target));
  assertFalse(inventory().ready(target));
  m.displays(inventory(711).ids,100);
  assertEquals(-1,m.pin()); // unlock cannot retarget a continuous session
 }
 @Test public void sleepingDesktopWaitsOnceAndStopRetiresTheOffer(){
  DockMemory.Inventory off=inventory();off.add(708,true,1,true,false);
  DockMemory m=new DockMemory(off.ids);
  assertEquals(708,m.pin());
  assertFalse(off.ready(m.pin()));
  m.offer();
  assertFalse(m.schedule(off));
  assertFalse(m.displays(inventory(708).ids,100)); // wake is not attach
  assertTrue(m.schedule(inventory(708)));
  assertFalse(m.schedule(inventory(708)));
  assertEquals(-1,m.settle(off)); // slept again during settle
  assertTrue(m.schedule(inventory(708)));
  assertEquals(708,m.settle(inventory(708)));
  assertFalse(m.schedule(inventory(708)));
  assertTrue(inventory(708).ready(m.pin()));
  StartupGate.State state=new StartupGate.State();
  assertEquals(StartupGate.Decision.OFFER,StartupGate.decide(state,StartupGate.Trigger.ATTACH,1,m.docked(),true,true,false,100));
  m.offer();
  assertFalse(m.schedule(off));
  m.cancelOffer();
  StartupGate.markShown(state); // Stop while waiting
  assertFalse(m.schedule(inventory(708)));
  assertEquals(-1,m.settle(inventory(708)));
  assertFalse(m.displays(off.ids,200));
  assertFalse(m.displays(inventory(708).ids,300));
  assertEquals(StartupGate.Decision.SKIP_SATISFIED,StartupGate.decide(state,StartupGate.Trigger.START,1,m.docked(),true,true,false,300));
  off.add(711,true,2,true,false);
  assertFalse(off.ready(711)); // sleeping candidate still makes the destination ambiguous
 }
 @Test public void changedInventoryAtSettleRetiresOfferEvenBeforeCallback(){
  for(DockMemory.Inventory changed:Arrays.asList(inventory(711),inventory(708,711),inventory())){
   DockMemory m=new DockMemory(inventory(708).ids);
   m.offer();assertTrue(m.schedule(inventory(708)));
   assertEquals(-1,m.settle(changed));
   assertFalse(m.schedule(inventory(708)));
   assertEquals(-1,m.settle(inventory(708)));
  }
 }
 @Test public void firstNoDisplayToDisplayTransitionTriggersOnce(){
  DockMemory m=new DockMemory(Collections.emptySet());
  assertTrue(m.displays(Collections.singleton(1),10));
  assertFalse(m.displays(Collections.singleton(1),20));
  assertFalse(m.displays(new HashSet<>(Arrays.asList(1,2)),30));
 }
 @Test public void startupAlreadyDockedNeverTriggers(){
  DockMemory m=new DockMemory(Collections.singleton(1));
  assertFalse(m.displays(Collections.singleton(1),10));
  assertFalse(m.displays(new HashSet<>(Arrays.asList(1,2)),20));
 }
 @Test public void detachRearmsForTheNextAttach(){
  DockMemory m=new DockMemory(Collections.emptySet());
  assertTrue(m.displays(Collections.singleton(1),10));
  assertFalse(m.displays(Collections.emptySet(),20)); // detach: never a trigger
  assertFalse(m.docked());
  assertTrue(m.displays(Collections.singleton(2),30));
 }
 @Test public void diagnosticsReportDisplayStateWithoutDeviceNames(){
  DockMemory m=new DockMemory(Collections.emptySet());
  assertEquals("External displays: 0. Docked: false.",m.diagnostics(0));
  m.displays(Collections.singleton(120),10);
  String d=m.diagnostics(20);
  assertTrue(d.contains("External displays: 1"));
  assertTrue(d.contains("Docked: true"));
  assertFalse(d.contains("Remember"));
  assertFalse(d.contains("Evidence"));
 }
}
