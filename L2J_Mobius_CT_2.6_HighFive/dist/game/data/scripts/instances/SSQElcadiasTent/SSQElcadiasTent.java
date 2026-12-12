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
package instances.SSQElcadiasTent;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10292_SevenSignsGirlOfDoubt.Q10292_SevenSignsGirlOfDoubt;
import quests.Q10293_SevenSignsForbiddenBookOfTheElmoreAdenKingdom.Q10293_SevenSignsForbiddenBookOfTheElmoreAdenKingdom;
import quests.Q10294_SevenSignsToTheMonasteryOfSilence.Q10294_SevenSignsToTheMonasteryOfSilence;
import quests.Q10296_SevenSignsOneWhoSeeksThePowerOfTheSeal.Q10296_SevenSignsOneWhoSeeksThePowerOfTheSeal;

/**
 * Defines the logic and behavior for the Elcadia's Tent instance zone.<br>
 * This class handles the script execution for this specific instance area.
 * @author Adry_85
 */
public class SSQElcadiasTent extends InstanceScript
{
	// NPCs
	private static final int ELCADIA = 32784;
	private static final int GRUFF_LOOKING_MAN = 32862;
	
	// Location
	private static final Location START_LOC = new Location(89797, -238081, -9632);
	
	// Misc
	private static final int TEMPLATE_ID = 158;
	
	/**
	 * Initializes the {@code SSQElcadiasTent} instance script.<br>
	 * This constructor sets up the required NPCs and talk IDs for the zone.
	 */
	public SSQElcadiasTent()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(GRUFF_LOOKING_MAN, ELCADIA);
		addStartNpc(GRUFF_LOOKING_MAN, ELCADIA);
		addTalkId(GRUFF_LOOKING_MAN, ELCADIA);
	}
	
	/**
	 * Shows the default dialog of the {@code Npc} when a {@code Player} talks to it.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks specific quest progress to determine if the player can enter the instance.<br>
	 * If requirements are met, it triggers the instance entry for the correct template.<br>
	 * Otherwise, it returns a default dialogue or finishes the instance.
	 * @param npc The {@code Npc} being interacted with.
	 * @param talker The {@code Player} initiating the conversation.
	 * @return A {@code String} containing the dialogue text or null.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		if (npc.getId() == GRUFF_LOOKING_MAN)
		{
			final QuestState girlOfDoubt = talker.getQuestState(Q10292_SevenSignsGirlOfDoubt.class.getSimpleName());
			final QuestState forbiddenBook = talker.getQuestState(Q10293_SevenSignsForbiddenBookOfTheElmoreAdenKingdom.class.getSimpleName());
			final QuestState monastery = talker.getQuestState(Q10294_SevenSignsToTheMonasteryOfSilence.class.getSimpleName());
			final QuestState powerOfSeal = talker.getQuestState(Q10296_SevenSignsOneWhoSeeksThePowerOfTheSeal.class.getSimpleName());
			if (((girlOfDoubt != null) && (girlOfDoubt.getMemoState() > 1) && (girlOfDoubt.getMemoState() < 9)) //
				|| ((girlOfDoubt != null) && girlOfDoubt.isCompleted() && (forbiddenBook == null)) //
				|| ((forbiddenBook != null) && forbiddenBook.isStarted()) //
				|| ((forbiddenBook != null) && forbiddenBook.isCompleted() && (monastery == null)) //
				|| ((powerOfSeal != null) && (powerOfSeal.getMemoState() > 2) && (powerOfSeal.getMemoState() < 4)))
			{
				enterInstance(talker, npc, TEMPLATE_ID);
			}
			else
			{
				return "32862-01.html";
			}
		}
		else
		{
			finishInstance(talker, 0);
		}
		
		return super.onTalk(npc, talker);
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It teleports the player to the starting location.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		player.teleToLocation(START_LOC, instance);
	}
	
	/**
	 * This is the entry point for the {@code SSQElcadiasTent} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new SSQElcadiasTent();
	}
}
