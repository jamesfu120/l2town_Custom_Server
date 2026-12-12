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
package ai.others.AdventurersGuide;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.actor.holders.player.DeathPenalty;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the artificial intelligence for the {@code AdventurersGuide} NPC.<br>
 * It defines the behaviors and actions performed by this specific guide script.
 * @author Mobius
 */
public class AdventurersGuide extends Script
{
	// NPC
	private static final int[] ADVENTURERS_GUIDE =
	{
		32327,
	};
	
	// Skills
	private static final SkillHolder[] COMMON_BUFFS =
	{
		new SkillHolder(4322, 1), // Adventurer's Wind Walk
		new SkillHolder(4323, 1), // Adventurer's Shield
		new SkillHolder(5637, 1), // Adventurer's Magic Barrier
	};
	private static final SkillHolder[] FIGHTER_BUFFS =
	{
		new SkillHolder(4324, 1), // Adventurer's Blessed Body
		new SkillHolder(4325, 1), // Adventurer's Vampiric Rage
		new SkillHolder(4326, 1), // Adventurer's Regeneration
	};
	private static final SkillHolder[] MAGE_BUFFS =
	{
		new SkillHolder(4328, 1), // Adventurer's Blessed Soul
		new SkillHolder(4329, 1), // Adventurer's Acumen
		new SkillHolder(4330, 1), // Adventurer's Concentration
		new SkillHolder(4331, 1), // Adventurer's Empower
	};
	private static final SkillHolder HASTE = new SkillHolder(4327, 1); // Adventurer's Haste
	private static final SkillHolder GREATER_HASTE = new SkillHolder(5632, 1); // Adventurer's Haste
	private static final SkillHolder LIFE_CUBIC = new SkillHolder(4338, 1); // Adventurer's Life Cubic
	private static final SkillHolder BLESS_PROTECTION = new SkillHolder(5182, 1); // Blessing of Protection
	
	// Misc
	private static final int MAX_LEVEL_HASTE = 39;
	private static final int MIN_LEVEL_SERVITOR_HASTE = 6;
	private static final int MAX_LEVEL_SERVITOR_HASTE = 75;
	private static final int MIN_LEVEL_LIFE_CUBIC = 16;
	private static final int MAX_LEVEL_LIFE_CUBIC = 34;
	private static final int MAX_LEVEL_PROTECTION = 39;
	
	/**
	 * Private constructor for the {@code AdventurersGuide} class.<br>
	 * This constructor initializes the NPC IDs and talk IDs.<br>
	 * It registers the required data for the script to function.
	 */
	private AdventurersGuide()
	{
		addStartNpc(ADVENTURERS_GUIDE);
		addTalkId(ADVENTURERS_GUIDE);
		addFirstTalkId(ADVENTURERS_GUIDE);
	}
	
	/**
	 * Handles specific events triggered by the Adventurers Guide.<br>
	 * It determines which HTML content to display or applies buffs based on the event type.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return The name of the HTML file to display or a success message.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "guide-01.html":
			case "guide-02.html":
			case "guide-03.html":
			{
				htmltext = event;
				break;
			}
			case "weakenBreath":
			{
				final DeathPenalty deathPenalty = player.getDeathPenalty();
				if (deathPenalty.getLevel() < 3)
				{
					htmltext = "guide-noBreath.html";
					break;
				}
				
				deathPenalty.setLevel(2);
				htmltext = "guide-cleanedBreath.html";
				break;
			}
			case "buffs":
			{
				final int level = player.getLevel();
				castBuffs(npc, player, COMMON_BUFFS);
				if (player.isMageClass())
				{
					castBuffs(npc, player, MAGE_BUFFS);
				}
				else
				{
					castBuffs(npc, player, FIGHTER_BUFFS);
					SkillCaster.triggerCast(npc, player, (level <= MAX_LEVEL_HASTE ? HASTE : GREATER_HASTE).getSkill());
				}
				
				if ((level >= MIN_LEVEL_LIFE_CUBIC) && (level <= MAX_LEVEL_LIFE_CUBIC))
				{
					SkillCaster.triggerCast(npc, player, LIFE_CUBIC.getSkill());
				}
				break;
			}
			case "servitorBuffs":
			{
				if (!player.hasServitors())
				{
					htmltext = "guide-noServitor.html";
					break;
				}
				
				final int level = player.getLevel();
				for (Summon servitor : player.getServitors().values())
				{
					castBuffs(npc, servitor, COMMON_BUFFS);
					castBuffs(npc, servitor, FIGHTER_BUFFS);
					castBuffs(npc, servitor, MAGE_BUFFS);
					if ((level >= MIN_LEVEL_SERVITOR_HASTE) && (level <= MAX_LEVEL_HASTE))
					{
						SkillCaster.triggerCast(npc, servitor, HASTE.getSkill());
					}
					else if ((level > MAX_LEVEL_HASTE) && (level <= MAX_LEVEL_SERVITOR_HASTE))
					{
						SkillCaster.triggerCast(npc, servitor, GREATER_HASTE.getSkill());
					}
				}
				break;
			}
			case "protection":
			{
				if ((player.getLevel() > MAX_LEVEL_PROTECTION) || (player.getPlayerClass().level() > 1))
				{
					htmltext = "guide-noProtection.html";
					break;
				}
				
				SkillCaster.triggerCast(npc, player, BLESS_PROTECTION.getSkill());
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the initial interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It returns the filename for the first dialogue.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * Casts each buff of a set from the guide on a target.
	 * @param npc The {@code Npc} casting the skills.
	 * @param target The {@code Creature} receiving the buffs.
	 * @param buffs The buffs to cast.
	 */
	private void castBuffs(Npc npc, Creature target, SkillHolder[] buffs)
	{
		for (SkillHolder holder : buffs)
		{
			SkillCaster.triggerCast(npc, target, holder.getSkill());
		}
	}
	
	/**
	 * This is the entry point for the {@code AdventurersGuide} class.<br>
	 * It initializes a new instance of the script to start the program.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new AdventurersGuide();
	}
}
