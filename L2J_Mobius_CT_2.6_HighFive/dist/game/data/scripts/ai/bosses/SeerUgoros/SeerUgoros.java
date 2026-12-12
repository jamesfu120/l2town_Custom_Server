/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package ai.bosses.SeerUgoros;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

import quests.Q00288_HandleWithCare.Q00288_HandleWithCare;
import quests.Q00423_TakeYourBestShot.Q00423_TakeYourBestShot;

/**
 * This class handles the artificial intelligence and behavior for the {@code SeerUgoros} boss.<br>
 * It manages specific quest interactions and combat logic for this entity.
 * @author RobikBobik
 */
public class SeerUgoros extends Script
{
	// NPCs
	private static final int SEER_UGOROS = 18863;
	private static final int BATRACOS = 32740;
	private static final int WEED_ID = 18867;
	
	// Items
	private static final int SEER_UGOROS_PASS = 15496;
	private static final int HIGH_GRADE_LIZARD_SCALE = 15497;
	private static final int MIDDLE_GRADE_LIZARD_SCALE = 15498;
	
	// Skill
	private static final Skill UGOROS_SKILL = SkillData.getInstance().getSkill(6426, 1);
	
	// Locations
	private static final Location UGOROS_SPAWN_LOCATION = new Location(96804, 85604, -3720, 34360);
	private static final Location BATRACOS_SPAWN_LOCATION = new Location(96782, 85918, -3720, 34360);
	private static final Location ENTER_LOCATION = new Location(95984, 85692, -3720);
	private static final Location EXIT_LOCATION = new Location(94763, 83562, -3425);
	
	// State
	private static final byte ALIVE = 0;
	private static final byte FIGHTING = 1;
	private static final byte DEAD = 2;
	
	// Misc
	protected static byte _state = DEAD;
	protected static boolean _weedAttack = false;
	private static boolean _weedKilledByPlayer = false;
	private static boolean _killedOneWeed = false;
	protected static Attackable _weed = null;
	protected static Attackable _ugoros = null;
	protected static Player _attacker = null;
	
	/**
	 * Private constructor for the {@code SeerUgoros} class.<br>
	 * This constructor initializes the NPC data and quest timers.<br>
	 * It sets up IDs for NPCs, skills, and regional events.
	 */
	private SeerUgoros()
	{
		addStartNpc(BATRACOS);
		addTalkId(BATRACOS);
		addKillId(SEER_UGOROS);
		addAttackId(WEED_ID);
		
		startScriptTimer("ugoros_respawn", 60000);
	}
	
	/**
	 * Handles various script events for the Seer Ugoros NPC.<br>
	 * It manages spawning, quest timers, and combat logic based on specific event strings.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string message or HTML content for the player, or null if no message is required.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "teleportInside":
			{
				if ((player != null) && (_state == ALIVE))
				{
					if (hasAtLeastOneQuestItem(player, SEER_UGOROS_PASS))
					{
						_state = FIGHTING;
						_attacker = player;
						_killedOneWeed = false;
						takeItems(player, SEER_UGOROS_PASS, 1);
						player.teleToLocation(ENTER_LOCATION);
						startScriptTimer("ugoros_attack", 2000);
						
						final QuestState qs = player.getQuestState(Q00288_HandleWithCare.class.getSimpleName());
						if (qs != null)
						{
							qs.set("drop", "1");
						}
					}
					else
					{
						final QuestState qs = player.getQuestState(Q00423_TakeYourBestShot.class.getSimpleName());
						if (qs == null)
						{
							return "<html><body>Gatekeeper Batracos:<br>You look too inexperienced to make a journey to see Tanta Seer Ugoros. If you can convince Chief Investigator Johnny that you should go, then I will let you pass. Johnny has been everywhere and done everything. He may not be of my people but he has my respect, and anyone who has his will in turn have mine as well.<br></body></html>";
						}
						
						return "<html><body>Gatekeeper Batracos:<br>Tanta Seer Ugoros is hard to find. You'll just have to keep looking.<br></body></html>";
					}
				}
				else
				{
					return "<html><body>Gatekeeper Batracos:<br>Tanta Seer Ugoros is hard to find. You'll just have to keep looking.<br></body></html>";
				}
				break;
			}
			case "teleport_back":
			{
				if (player != null)
				{
					player.teleToLocation(EXIT_LOCATION);
					_attacker = null;
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timed steps of the Seer Ugoros fight.
	 * @param event The name of the event triggered.
	 * @param npc The {@code Npc} associated with the event.
	 * @param player The {@code Player} associated with the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "ugoros_respawn":
			{
				if (_ugoros == null)
				{
					_ugoros = addSpawn(SEER_UGOROS, UGOROS_SPAWN_LOCATION, false, 0).asAttackable();
					_state = ALIVE;
					broadcastInRegion(_ugoros, NpcStringId.LISTEN_OH_TANTAS_I_HAVE_RETURNED_THE_PROPHET_YUGOROS_OF_THE_BLACK_ABYSS_IS_WITH_ME_SO_DO_NOT_BE_AFRAID);
					startScriptTimer("ugoros_shout", 120000);
				}
				break;
			}
			case "ugoros_shout":
			{
				if (_state == FIGHTING)
				{
					if (_attacker == null)
					{
						_state = ALIVE;
					}
					else if ((_ugoros == null) || (_attacker.calculateDistance2D(_ugoros) > 2000))
					{
						_state = ALIVE;
						_attacker = null;
					}
				}
				else if (_state == ALIVE)
				{
					broadcastInRegion(_ugoros, NpcStringId.LISTEN_OH_TANTAS_THE_BLACK_ABYSS_IS_FAMISHED_FIND_SOME_FRESH_OFFERINGS);
				}
				
				startScriptTimer("ugoros_shout", 120000);
				break;
			}
			case "ugoros_attack":
			{
				if (_attacker != null)
				{
					changeAttackTarget(_attacker);
					final NpcSay packet = new NpcSay(_ugoros.getObjectId(), ChatType.NPC_GENERAL, _ugoros.getId(), NpcStringId.WELCOME_S1_LET_US_SEE_IF_YOU_HAVE_BROUGHT_A_WORTHY_OFFERING_FOR_THE_BLACK_ABYSS);
					packet.addStringParameter(_attacker.getName());
					_ugoros.broadcastPacket(packet);
					cancelScriptTimer("THINK_ATTACK", _ugoros);
					
					startScriptTimer("THINK_ATTACK", 1000, 3000, _ugoros);
				}
				break;
			}
			case "weed_check":
			{
				if (_weedAttack && (_ugoros != null) && (_weed != null))
				{
					if (_weed.isDead() && !_weedKilledByPlayer)
					{
						_killedOneWeed = true;
						_weed = null;
						_weedAttack = false;
						_ugoros.getStatus().setCurrentHp(_ugoros.getStatus().getCurrentHp() + (_ugoros.getMaxHp() * 0.2));
						_ugoros.broadcastPacket(new NpcSay(_ugoros.getObjectId(), ChatType.NPC_GENERAL, _ugoros.getId(), NpcStringId.WHAT_A_FORMIDABLE_FOE_BUT_I_HAVE_THE_ABYSS_WEED_GIVEN_TO_ME_BY_THE_BLACK_ABYSS_LET_ME_SEE));
					}
					else
					{
						startScriptTimer("weed_check", 2000);
					}
				}
				else
				{
					_weed = null;
					_weedAttack = false;
				}
				break;
			}
			case "ugoros_expel":
			{
				if (_attacker != null)
				{
					_attacker.teleToLocation(EXIT_LOCATION);
					_attacker = null;
				}
				break;
			}
			case "THINK_ATTACK":
			{
				if ((_state == FIGHTING) && (_attacker != null) && !_attacker.isDead())
				{
					if (_weedAttack && (_weed != null))
					{
						// Dummy, just wait.
					}
					else if (getRandom(10) < 6)
					{
						_weed = null;
						World.forFirstVisibleObjectInRange(_ugoros, Attackable.class, 2000, attackable -> !attackable.isDead() && (attackable.getId() == WEED_ID), attackable ->
						{
							_weedAttack = true;
							_weed = attackable;
							changeAttackTarget(_weed);
							startScriptTimer("weed_check", 1000);
						});
						
						if (_weed == null)
						{
							changeAttackTarget(_attacker);
						}
					}
					else
					{
						changeAttackTarget(_attacker);
					}
				}
				else
				{
					_state = ALIVE;
					_attacker = null;
					cancelScriptTimer("THINK_ATTACK", _ugoros);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks if the target is a specific weed and triggers unique events.<br>
	 * It also handles the death of the {@code Npc} after it takes damage.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isPet Whether the attack was performed by a pet.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isPet)
	{
		if (npc.isDead())
		{
			return;
		}
		
		if ((_ugoros != null) && (_weed != null) && npc.equals(_weed))
		{
			// Reset weed
			_weed = null;
			
			// Reset attack state
			_weedAttack = false;
			
			// Set it
			_weedKilledByPlayer = true;
			
			// Complain
			_ugoros.broadcastPacket(new NpcSay(_ugoros.getObjectId(), ChatType.NPC_GENERAL, _ugoros.getId(), NpcStringId.NO_HOW_DARE_YOU_STOP_ME_FROM_USING_THE_ABYSS_WEED_DO_YOU_KNOW_WHAT_YOU_HAVE_DONE));
			
			// Cancel current think-task
			cancelScriptTimer("THINK_ATTACK", _ugoros);
			
			// Re-setup task to re-think attack again
			startScriptTimer("THINK_ATTACK", 500, 3000, _ugoros);
		}
		
		npc.doDie(attacker);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles the death logic for the boss.<br>
	 * It manages quest rewards and spawns new entities.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		cancelScriptTimer("THINK_ATTACK", _ugoros);
		
		_state = DEAD;
		broadcastInRegion(_ugoros, NpcStringId.AH_HOW_COULD_I_LOSE_OH_BLACK_ABYSS_RECEIVE_ME);
		_ugoros = null;
		
		addSpawn(BATRACOS, BATRACOS_SPAWN_LOCATION, false, 60000);
		
		startScriptTimer("ugoros_expel", 50000);
		startScriptTimer("ugoros_respawn", 60000);
		
		final QuestState qs = killer.getQuestState(Q00288_HandleWithCare.class.getSimpleName());
		if ((qs != null) && qs.isCond(1) && (qs.getInt("drop") == 1))
		{
			if (_killedOneWeed)
			{
				giveItems(killer, MIDDLE_GRADE_LIZARD_SCALE, 1);
				qs.setCond(2, true);
			}
			else
			{
				giveItems(killer, HIGH_GRADE_LIZARD_SCALE, 1);
				qs.setCond(3, true);
			}
			
			qs.unset("drop");
		}
	}
	
	/**
	 * Sends a shout message from an {@code Npc} to all nearby players.<br>
	 * The message is sent to everyone within a range of 6000 units.
	 * @param npc The {@code Npc} that will perform the broadcast.
	 * @param npcString The {@code NpcStringId} containing the text to display.
	 */
	private void broadcastInRegion(Npc npc, NpcStringId npcString)
	{
		if (npc == null)
		{
			return;
		}
		
		final NpcSay npcSay = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), npcString);
		World.forEachVisibleObjectInRange(npc, Player.class, 6000, player ->
		{
			player.sendPacket(npcSay);
		});
	}
	
	/**
	 * Updates the boss's current target to a specific creature.<br>
	 * This method resets the AI intentions and clears existing aggro.<br>
	 * It handles different behaviors based on whether the attacker is an {@code Attackable}.
	 * @param attacker The {@code Creature} that the boss will now target.
	 */
	protected void changeAttackTarget(Creature attacker)
	{
		_ugoros.getAI().setIntentionIdle();
		_ugoros.clearAggroList();
		_ugoros.setTarget(attacker);
		
		if (attacker instanceof Attackable)
		{
			_weedKilledByPlayer = false;
			_ugoros.disableSkill(UGOROS_SKILL, 100000);
			_ugoros.setRunning();
			_ugoros.addDamageHate(attacker, 0, Integer.MAX_VALUE);
		}
		else
		{
			_ugoros.enableSkill(UGOROS_SKILL);
			_ugoros.addDamageHate(attacker, 0, 99);
			_ugoros.setWalking();
		}
		
		_ugoros.getAI().setIntentionAttack(attacker);
	}
	
	/**
	 * This is the entry point for the {@code SeerUgoros} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new SeerUgoros();
	}
}
