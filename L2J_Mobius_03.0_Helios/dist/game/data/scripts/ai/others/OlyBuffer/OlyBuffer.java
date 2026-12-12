/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package ai.others.OlyBuffer;

import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the artificial intelligence for an Olympiad buffer.<br>
 * It manages how the NPC provides buffs to players during competition events.
 * @author St3eT
 */
public class OlyBuffer extends Script
{
	// NPC
	private static final int OLYMPIAD_BUFFER = 36402;
	
	// Skills
	private static final SkillHolder KNIGHT = new SkillHolder(14744, 1); // Olympiad - Knight's Harmony
	private static final SkillHolder WARRIOR = new SkillHolder(14745, 1); // Olympiad - Warrior's Harmony
	private static final SkillHolder WIZARD = new SkillHolder(14746, 1); // Olympiad - Wizard's Harmony
	private static final SkillHolder[] BUFFS =
	{
		new SkillHolder(14738, 1), // Olympiad - Horn Melody
		new SkillHolder(14739, 1), // Olympiad - Drum Melody
		new SkillHolder(14740, 1), // Olympiad - Pipe Organ Melody
		new SkillHolder(14741, 1), // Olympiad - Guitar Melody
		new SkillHolder(14742, 1), // Olympiad - Harp Melody
		new SkillHolder(14743, 1), // Olympiad - Lute Melody
	};
	
	/**
	 * Private constructor for the {@code OlyBuffer} class.<br>
	 * This constructor initializes the script and registers necessary NPCs if Olympiad is enabled.
	 */
	private OlyBuffer()
	{
		if (OlympiadConfig.OLYMPIAD_ENABLED)
		{
			addStartNpc(OLYMPIAD_BUFFER);
			addFirstTalkId(OLYMPIAD_BUFFER);
			addTalkId(OLYMPIAD_BUFFER);
		}
	}
	
	/**
	 * Handles the initial interaction when a player talks to an {@code Npc}.<br>
	 * It determines which HTML file to display based on the NPC's script value.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		if (npc.isScriptValue(0))
		{
			htmltext = "olympiad_master001.htm";
		}
		
		return htmltext;
	}
	
	/**
	 * Handles specific events for the Olympiad Buffer NPC.<br>
	 * It applies different buffs based on the provided event name.<br>
	 * The method also sets a script value and schedules the NPC to be deleted.
	 * @param event The type of event to trigger, such as "guardian", "berserker", or "magician".
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} instance receiving the buffs.
	 * @return A {@code String} representing the HTML file to display.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "guardian":
			{
				htmltext = applyBuffs(npc, player, KNIGHT.getSkill());
				break;
			}
			case "berserker":
			{
				htmltext = applyBuffs(npc, player, WARRIOR.getSkill());
				break;
			}
			case "magician":
			{
				htmltext = applyBuffs(npc, player, WIZARD.getSkill());
				break;
			}
		}
		
		npc.setScriptValue(1);
		htmltext = "olympiad_master003.htm";
		startScriptTimer("DELETE_ME", 5000, npc);
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "DELETE_ME":
			{
				npc.deleteMe();
				break;
			}
		}
	}
	
	/**
	 * This method applies a series of buffs to a {@code Player}.<br>
	 * It triggers all standard melody skills from the {@code BUFFS} array.<br>
	 * It also casts the specific {@code Skill} provided as an argument.
	 * @param npc The {@code Npc} performing the actions.
	 * @param player The {@code Player} receiving the buffs.
	 * @param skill The specific {@code Skill} to be cast last.
	 * @return This method returns {@code null}.
	 */
	private String applyBuffs(Npc npc, Player player, Skill skill)
	{
		for (SkillHolder holder : BUFFS)
		{
			SkillCaster.triggerCast(npc, player, holder.getSkill());
		}
		
		SkillCaster.triggerCast(npc, player, skill);
		return null;
	}
	
	/**
	 * This is the entry point for the {@code OlyBuffer} application.<br>
	 * It initializes a new instance of the {@code OlyBuffer} class.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new OlyBuffer();
	}
}
