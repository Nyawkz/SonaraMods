package dev.sonara.bizarre.entity;
public enum StandAnimation {
 IDLE(0),SUMMON(18),DISMISS(12),PUNCH(12),BARRAGE(30),HEAVY(20),ABILITY(22),DEFEND(18),HURT(10),VICTORY(48);
 private final int duration;
 StandAnimation(int duration){this.duration=duration;}
 public int duration(){return duration;}
 public static StandAnimation fromId(int id){StandAnimation[] values=values();return id<0||id>=values.length?IDLE:values[id];}
}
