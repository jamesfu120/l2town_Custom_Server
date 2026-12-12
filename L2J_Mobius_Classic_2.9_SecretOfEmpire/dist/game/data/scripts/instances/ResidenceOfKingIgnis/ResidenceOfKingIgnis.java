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
package instances.ResidenceOfKingIgnis;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * This class handles the logic for the {@code ResidenceOfKingIgnis} instance.<br>
 * It manages the progression, events, and NPC behaviors specific to this dungeon.
 * @author RobikBobik
 * @NOTE: Retail like working - I get informations from wiki and youtube video.
 */
public class ResidenceOfKingIgnis extends InstanceScript
{
	// NPCs
	private static final int TARA = 34047;
	private static final int FREYA = 29109;
	private static final int IGNIS = 29105;
	
	// Skills
	private static final SkillHolder FIRE_RAGE = new SkillHolder(50050, 1);
	private static final SkillHolder FREYA_SAFETY_ZONE = new SkillHolder(50052, 1);
	
	// Misc
	private static final int TEMPLATE_ID = 195;
	private static final Map<Player, Integer> _playerFireRage = new ConcurrentHashMap<>();
	
	/**
	 * Initializes the {@code ResidenceOfKingIgnis} instance script.<br>
	 * Sets up the required NPCs and interaction IDs for this zone.
	 */
	public ResidenceOfKingIgnis()
	{
		super(TEMPLATE_ID);
		addStartNpc(TARA);
		addTalkId(FREYA);
		addKillId(IGNIS);
		addAttackId(IGNIS);
		addInstanceLeaveId(TEMPLATE_ID);
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * This method processes logic for entering the zone and using special skills.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 * @return A {@code null} value after processing the event.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "ENTER":
			{
				enterInstance(player, npc, TEMPLATE_ID);
				_playerFireRage.put(player, 0);
				break;
			}
			case "REMOVE_FIRE_RAGE":
			{
				if (player.isAffectedBySkill(FIRE_RAGE.getSkillId()))
				{
					final int playerFireRage = _playerFireRage.getOrDefault(player, 0);
					if (playerFireRage < 5)
					{
						_playerFireRage.put(player, playerFireRage + 1);
						
						final Instance world = player.getInstanceWorld();
						if (world != null)
						{
							final Npc Freya = world.getNpc(FREYA);
							if (Freya != null)
							{
								Freya.doCast(FREYA_SAFETY_ZONE.getSkill());
								Freya.broadcastSay(ChatType.NPC_SHOUT, "Bless with you. Let's finish fight!");
							}
						}
						break;
					}
					
					npc.broadcastSay(ChatType.NPC_SHOUT, "You cannot use my power again.");
					player.sendMessage("Freya: You cannot use my power again.");
					break;
				}
				
				npc.broadcastSay(ChatType.NPC_SHOUT, "I help you only when you affected by Fire Rage skill.");
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timer events triggered within the instance.<br>
	 * This method processes the fire rage casting of the {@code Npc}.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "CAST_FIRE_RAGE":
			{
				if (SkillCaster.checkUseConditions(npc, FIRE_RAGE.getSkill()))
				{
					npc.doCast(FIRE_RAGE.getSkill());
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when a player attacks an {@code Npc}.<br>
	 * This method is triggered during combat events.
	 * @param npc The target {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt in this hit.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used to perform the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		startScriptTimer("CAST_FIRE_RAGE", 1000, npc);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It checks if the {@code Instance} world exists.<br>
	 * If it exists, the instance is finished.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the target was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			world.finishInstance();
		}
	}
	
	/**
	 * This method serves as the entry point for the {@code ResidenceOfKingIgnis} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ResidenceOfKingIgnis();
	}
}
