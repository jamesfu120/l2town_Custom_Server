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
package instances.SSQSanctumOfTheLordsOfDawn;

import java.util.List;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

import quests.Q00195_SevenSignsSecretRitualOfThePriests.Q00195_SevenSignsSecretRitualOfThePriests;

/**
 * This class manages the logic for the {@code SSQSanctumOfTheLordsOfDawn} instance zone.<br>
 * It handles the specific scripts and mechanics required for this quest area.
 * @author Adry_85
 */
public class SSQSanctumOfTheLordsOfDawn extends InstanceScript
{
	// NPCs
	private static final int GUARDS_OF_THE_DAWN = 18834;
	private static final int GUARDS_OF_THE_DAWN_2 = 18835;
	private static final int GUARDS_OF_THE_DAWN_3 = 27351;
	private static final int LIGHT_OF_DAWN = 32575;
	private static final int PASSWORD_ENTRY_DEVICE = 32577;
	private static final int IDENTITY_CONFIRM_DEVICE = 32578;
	private static final int DARKNESS_OF_DAWN = 32579;
	private static final int SHELF = 32580;
	
	// Item
	private static final int IDENTITY_CARD = 13822;
	
	// Skill
	private static final SkillHolder GUARD_SKILL = new SkillHolder(5978, 1);
	
	// Location
	private static final Location ENTER = new Location(-76161, 213401, -7120, 0);
	
	// Misc
	private static final int TEMPLATE_ID = 111;
	private static final int DOOR_ONE = 17240001;
	private static final int DOOR_TWO = 17240003;
	private static final int DOOR_THREE = 17240005;
	private static final Location[] SAVE_POINT =
	{
		new Location(-75775, 213415, -7120),
		new Location(-74959, 209240, -7472),
		new Location(-77699, 208905, -7640),
		new Location(-79939, 205857, -7888),
	};
	
	/**
	 * Initializes the {@code SSQSanctumOfTheLordsOfDawn} instance script.<br>
	 * This constructor sets up the starting NPCs and interaction IDs.<br>
	 * It also defines which NPCs trigger aggro when a player enters their range.
	 */
	public SSQSanctumOfTheLordsOfDawn()
	{
		super(TEMPLATE_ID);
		addStartNpc(LIGHT_OF_DAWN);
		addTalkId(LIGHT_OF_DAWN, IDENTITY_CONFIRM_DEVICE, PASSWORD_ENTRY_DEVICE, DARKNESS_OF_DAWN, SHELF);
		addAggroRangeEnterId(GUARDS_OF_THE_DAWN, GUARDS_OF_THE_DAWN_2, GUARDS_OF_THE_DAWN_3);
	}
	
	/**
	 * Handles specific script events for the instance.<br>
	 * It manages spawning groups and teleporting players based on NPC interactions.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "spawn":
			{
				final Instance world = player.getInstanceWorld();
				if (world != null)
				{
					world.spawnGroup("high_priest_of_dawn");
					player.sendPacket(SystemMessageId.BY_USING_THE_SKILL_OF_EINHASAD_S_HOLY_SWORD_DEFEAT_THE_EVIL_LILIMS);
				}
				break;
			}
			case "teleportPlayer":
			{
				final int npcId = npc.getId();
				switch (npcId)
				{
					case GUARDS_OF_THE_DAWN:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, "Intruder! Protect the Priests of Dawn!");
						break;
					}
					case GUARDS_OF_THE_DAWN_2:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, "How dare you intrude with that transformation! Get lost!");
						break;
					}
					case GUARDS_OF_THE_DAWN_3:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, "Who are you?! A new face like you can't approach this place!");
						break;
					}
				}
				
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					boolean teleported = false;
					for (Npc monster : world.getParameters().getList("save_point1", Npc.class))
					{
						if ((monster != null) && (monster.getObjectId() == npcId))
						{
							teleported = true;
							player.teleToLocation(SAVE_POINT[0], 0);
							break;
						}
					}
					
					if (!teleported)
					{
						for (Npc monster : world.getParameters().getList("save_point2", Npc.class))
						{
							if ((monster != null) && (monster.getObjectId() == npcId))
							{
								teleported = true;
								player.teleToLocation(SAVE_POINT[1], 0);
								break;
							}
						}
					}
					
					if (!teleported)
					{
						for (Npc monster : world.getParameters().getList("save_point3", Npc.class))
						{
							if ((monster != null) && (monster.getObjectId() == npcId))
							{
								teleported = true;
								player.teleToLocation(SAVE_POINT[2], 0);
								break;
							}
						}
					}
					
					if (!teleported)
					{
						for (Npc monster : world.getParameters().getList("save_point4", Npc.class))
						{
							if ((monster != null) && (monster.getObjectId() == npcId))
							{
								player.teleToLocation(SAVE_POINT[3], 0);
								break;
							}
						}
					}
				}
			}
		}
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It spawns the necessary guards and sets up save points on the first entry.<br>
	 * The player is then teleported to the entrance location.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		if (firstEnter)
		{
			// Spawn guards and set save points
			for (int i = 1; i <= 4; i++)
			{
				final List<Npc> npcs = instance.spawnGroup("save_point" + i);
				for (Npc npc : npcs)
				{
					npc.setScriptValue(i - 1);
				}
			}
		}
		
		player.teleToLocation(ENTER, instance);
	}
	
	/**
	 * Handles the interaction logic when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks quest conditions and items to trigger instance events or open doors.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the HTML file ID for the dialogue.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		switch (npc.getId())
		{
			case LIGHT_OF_DAWN:
			{
				final QuestState qs = talker.getQuestState(Q00195_SevenSignsSecretRitualOfThePriests.class.getSimpleName());
				if ((qs != null) && qs.isCond(3) && hasQuestItems(talker, IDENTITY_CARD) && (talker.getTransformationId() == 113))
				{
					enterInstance(talker, npc, TEMPLATE_ID);
					return "32575-01.html";
				}
				
				return "32575-02.html";
			}
			case IDENTITY_CONFIRM_DEVICE:
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					if (hasQuestItems(talker, IDENTITY_CARD) && (talker.getTransformationId() == 113))
					{
						if (world.isStatus(0))
						{
							talker.sendPacket(SystemMessageId.BY_USING_THE_INVISIBLE_SKILL_SNEAK_INTO_THE_DAWN_S_DOCUMENT_STORAGE);
							talker.sendPacket(SystemMessageId.MALE_GUARDS_CAN_DETECT_THE_CONCEALMENT_BUT_THE_FEMALE_GUARDS_CANNOT);
							talker.sendPacket(SystemMessageId.FEMALE_GUARDS_NOTICE_THE_DISGUISES_FROM_FAR_AWAY_BETTER_THAN_THE_MALE_GUARDS_DO_SO_BEWARE);
							world.openCloseDoor(DOOR_ONE, true);
							world.setStatus(1);
							npc.decayMe();
						}
						else if (world.isStatus(1))
						{
							world.openCloseDoor(DOOR_TWO, true);
							world.setStatus(2);
							npc.decayMe();
							playMovie(talker, Movie.SSQ_RITUAL_OF_PRIEST);
							startScriptTimer("spawn", 35000, talker);
						}
						
						return "32578-01.html";
					}
					
					return "32578-02.html";
				}
				break;
			}
			case PASSWORD_ENTRY_DEVICE:
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					world.openCloseDoor(DOOR_THREE, true);
					return "32577-01.html";
				}
				break;
			}
			case DARKNESS_OF_DAWN:
			{
				finishInstance(talker, 0);
				return "32579-01.html";
			}
			case SHELF:
			{
				finishInstance(talker);
				talker.teleToLocation(-75925, 213399, -7128);
				return "32580-01.html";
			}
		}
		
		return "";
	}
	
	/**
	 * This method is called when a {@code Player} enters the aggro range of an {@code Npc}.<br>
	 * It triggers a specific skill effect and starts a teleport timer.
	 * @param npc The {@code Npc} that the player has entered the aggro range of.
	 * @param player The {@code Player} who entered the aggro range.
	 * @param isSummon A boolean indicating if the {@code Npc} was summoned.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		npc.disableCoreAI(true); // disable core AI
		npc.broadcastPacket(new MagicSkillUse(npc, player, GUARD_SKILL.getSkillId(), 1, 2000, 1));
		startScriptTimer("teleportPlayer", 2000, npc, player);
	}
	
	/**
	 * This method serves as the entry point for the application.<br>
	 * It initializes a new instance of {@code SSQSanctumOfTheLordsOfDawn}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new SSQSanctumOfTheLordsOfDawn();
	}
}
