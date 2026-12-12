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
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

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
	private static final SkillHolder[] ALLOWED_BUFFS =
	{
		new SkillHolder(1086, 2), // Haste - Atk. Spd. +33%.
		new SkillHolder(1085, 3), // Acumen - Casting Spd. +30%.
		new SkillHolder(1204, 2), // Wind Walk - Speed +33.
		new SkillHolder(1068, 3), // Might - P. Atk. +15%.
		new SkillHolder(1040, 3), // Shield - P. Def. +15%.
		new SkillHolder(1036, 2), // Magic Barrier - M. Def. +30%.
		new SkillHolder(1045, 4), // Blessed Body - Max HP +25%.
		new SkillHolder(1048, 4), // Blessed Soul - Max MP +25%.
		new SkillHolder(1062, 2), // Berserker Spirit - P. Def. -8%, M. Def. -16%, P. Evasion -4, P. Atk. +8%, M. Atk. +16%, Atk. Spd. +8%, Casting Spd. +8% and Speed +8.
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
		if (npc.getScriptValue() < 5)
		{
			htmltext = "OlyBuffer-index.html";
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
		if (event.startsWith("giveBuff;") && (npc.getScriptValue() < 5))
		{
			final int buffId = Integer.parseInt(event.replace("giveBuff;", ""));
			if (ALLOWED_BUFFS[buffId] != null)
			{
				npc.setScriptValue(npc.getScriptValue() + 1);
				final Skill skill = ALLOWED_BUFFS[buffId].getSkill();
				player.sendPacket(new MagicSkillUse(npc, player, skill.getDisplayId(), skill.getLevel(), 0, 0));
				skill.applyEffects(npc, player);
				htmltext = "OlyBuffer-afterBuff.html";
			}
			
			if (npc.getScriptValue() >= 5)
			{
				htmltext = "OlyBuffer-noMore.html";
				startScriptTimer("DELETE_ME", 5000, npc);
			}
		}
		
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
	 * This is the entry point for the {@code OlyBuffer} application.<br>
	 * It initializes a new instance of the {@code OlyBuffer} class.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new OlyBuffer();
	}
}
