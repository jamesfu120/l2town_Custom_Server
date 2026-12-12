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
package ai.others.TerritoryManagers;

import org.l2jmobius.gameserver.data.xml.MultisellData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * This class handles the retail AI logic for {@code TerritoryManager} NPCs.<br>
 * It manages how these entities interact with players and the game world.
 * @author Zoey76
 */
public class TerritoryManagers extends Script
{
	private static final int[] preciousSoul1ItemIds =
	{
		7587,
		7588,
		7589,
		7597,
		7598,
		7599
	};
	private static final int[] preciousSoul2ItemIds =
	{
		7595
	};
	private static final int[] preciousSoul3ItemIds =
	{
		7678,
		7591,
		7592,
		7593
	};
	
	/**
	 * Private constructor for the {@code TerritoryManagers} class.<br>
	 * It initializes the required talk IDs and start NPCs for the territory system.
	 */
	private TerritoryManagers()
	{
		for (int i = 0; i < 9; i++)
		{
			addFirstTalkId(36490 + i);
			addTalkId(36490 + i);
			addStartNpc(36490 + i);
		}
	}
	
	/**
	 * Handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * It checks if the player meets the required level and class requirements.<br>
	 * If requirements are not met, it returns a specific error message.<br>
	 * Otherwise, it returns the default dialogue for that NPC.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if ((player.getPlayerClass().level() < 2) || (player.getLevel() < 40))
		{
			// If the player does not have the second class transfer or is under level 40, it cannot continue.
			return "36490-08.html";
		}
		
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles various events for the Territory Manager NPC.<br>
	 * It processes logic for buying products, making a player noble, and calculating or receiving rewards.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance interacting with the player.
	 * @param player The {@code Player} instance triggering the event.
	 * @return A {@code String} containing the HTML text or the original event name.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final int npcId = npc.getId();
		final int itemId = 13757 + (npcId - 36490);
		final int territoryId = 81 + (npcId - 36490);
		switch (event)
		{
			case "36490-04.html":
			{
				// L2J Custom for minimum badges required.
				final int objectId = npc.getObjectId();
				final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
				html.setFile(player, "data/scripts/ai/others/TerritoryManagers/36490-04.html");
				html.replace("%badge%", String.valueOf(TerritoryWarManager.MINTWBADGEFORNOBLESS));
				player.sendPacket(html);
				break;
			}
			case "BuyProducts":
			{
				if (player.getInventory().getItemByItemId(itemId) != null)
				{
					// If the player has at least one Territory Badges then show the multisell.
					final int multiSellId = 364900001 + ((npcId - 36490) * 10000);
					MultisellData.getInstance().separateAndSend(multiSellId, player, npc, false);
				}
				else
				{
					// If the player does not have Territory Badges, it cannot continue.
					htmltext = "36490-02.html";
				}
				break;
			}
			case "MakeMeNoble":
			{
				if (player.getInventory().getInventoryItemCount(itemId, -1) < TerritoryWarManager.MINTWBADGEFORNOBLESS)
				{
					// If the player does not have enough Territory Badges, it cannot continue.
					htmltext = "36490-02.html";
				}
				else if (player.isNoble())
				{
					// If the player is already Noblesse, it cannot continue.
					htmltext = "36490-05.html";
				}
				else if (player.getLevel() < 75)
				{
					// If the player is not level 75 or greater, it cannot continue.
					htmltext = "36490-06.html";
				}
				else
				{
					// Complete the Noblesse related quests.
					// Possessor of a Precious Soul - 1 (241)
					processNoblesseQuest(player, 241, preciousSoul1ItemIds);
					
					// Possessor of a Precious Soul - 2 (242)
					processNoblesseQuest(player, 242, preciousSoul2ItemIds);
					
					// Possessor of a Precious Soul - 3 (246)
					processNoblesseQuest(player, 246, preciousSoul3ItemIds);
					
					// Possessor of a Precious Soul - 4 (247)
					processNoblesseQuest(player, 247, null);
					
					// Take the Territory Badges.
					player.destroyItemByItemId(ItemProcessType.FEE, itemId, TerritoryWarManager.MINTWBADGEFORNOBLESS, npc, true);
					
					// Give Noblesse Tiara to the player.
					player.addItem(ItemProcessType.REWARD, 7694, 1, npc, true);
					
					// Set Noblesse status to the player.
					player.setNoble(true);
					player.updateUserInfo();
					
					// Complete the sub-class related quest.
					// Complete quest Seeds of Chaos (236) for Kamael characters.
					// Complete quest Mimir's Elixir (235) for other races characters.
					final Quest q = ScriptManager.getInstance().getQuest((player.getRace() == Race.KAMAEL) ? 236 : 235);
					if (q != null)
					{
						QuestState qs = player.getQuestState(q.getName());
						if (qs == null)
						{
							qs = q.newQuestState(player);
							qs.setState(State.STARTED);
						}
						
						// Completes the quest.
						qs.exitQuest(false);
					}
					
					// Remove the following item: Caradine's Letter.
					deleteIfExist(player, 7678, npc);
					
					// Caradine's Letter
					deleteIfExist(player, 7679, npc);
					
					// Star of Destiny
					deleteIfExist(player, 5011, npc);
					
					// Virgil's Letter
					deleteIfExist(player, 1239, npc);
					
					// Arkenia's Letter
					deleteIfExist(player, 1246, npc);
				}
				break;
			}
			case "CalcRewards":
			{
				final int[] reward = TerritoryWarManager.getInstance().calcReward(player);
				final int objectId = npc.getObjectId();
				final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
				if (TerritoryWarManager.getInstance().isTWInProgress() || (reward[0] == 0))
				{
					html.setFile(player, "data/scripts/ai/others/TerritoryManagers/reward-0a.html");
				}
				else if (reward[0] != territoryId)
				{
					html.setFile(player, "data/scripts/ai/others/TerritoryManagers/reward-0b.html");
					html.replace("%castle%", CastleManager.getInstance().getCastleById(reward[0] - 80).getName());
				}
				else if (reward[1] == 0)
				{
					html.setFile(player, "data/scripts/ai/others/TerritoryManagers/reward-0a.html");
				}
				else
				{
					html.setFile(player, "data/scripts/ai/others/TerritoryManagers/reward-1.html");
					html.replace("%castle%", CastleManager.getInstance().getCastleById(reward[0] - 80).getName());
					html.replace("%badge%", String.valueOf(reward[1]));
					html.replace("%adena%", String.valueOf(reward[1] * 5000));
				}
				
				html.replace("%territoryId%", String.valueOf(territoryId));
				html.replace("%objectId%", String.valueOf(objectId));
				player.sendPacket(html);
				player.sendPacket(ActionFailed.STATIC_PACKET);
				break;
			}
			case "ReceiveRewards":
			{
				final Integer mappedBadge = TerritoryWarManager.TERRITORY_ITEM_IDS.get(territoryId);
				final int badgeId = (mappedBadge != null) ? mappedBadge : 57;
				
				final int[] reward = TerritoryWarManager.getInstance().calcReward(player);
				final int objectId = npc.getObjectId();
				final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
				if (TerritoryWarManager.getInstance().isTWInProgress() || (reward[0] == 0))
				{
					html.setFile(player, "data/scripts/ai/others/TerritoryManagers/reward-0a.html");
				}
				else if (reward[0] != territoryId)
				{
					html.setFile(player, "data/scripts/ai/others/TerritoryManagers/reward-0b.html");
					html.replace("%castle%", CastleManager.getInstance().getCastleById(reward[0] - 80).getName());
				}
				else if (reward[1] == 0)
				{
					html.setFile(player, "data/scripts/ai/others/TerritoryManagers/reward-0a.html");
				}
				else
				{
					html.setFile(player, "data/scripts/ai/others/TerritoryManagers/reward-2.html");
					player.addItem(ItemProcessType.REWARD, badgeId, reward[1], npc, true);
					player.addAdena(ItemProcessType.REWARD, reward[1] * 5000, npc, true);
					TerritoryWarManager.getInstance().resetReward(player);
				}
				
				html.replace("%objectId%", String.valueOf(objectId));
				player.sendPacket(html);
				player.sendPacket(ActionFailed.STATIC_PACKET);
				break;
			}
			default:
			{
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the completion of a Noblesse quest for a specific player.<br>
	 * It checks if the quest exists and updates the player's progress.<br>
	 * If the quest is active, it removes required items from the inventory.<br>
	 * Finally, it marks the quest as completed.
	 * @param player The {@code Player} who is completing the quest.
	 * @param questId The unique identifier for the quest to process.
	 * @param itemIds An array of {@code int} IDs representing the items to remove.
	 */
	private void processNoblesseQuest(Player player, int questId, int[] itemIds)
	{
		final Quest q = ScriptManager.getInstance().getQuest(questId);
		if (q == null)
		{
			return;
		}
		
		QuestState qs = player.getQuestState(q.getName());
		if (qs == null)
		{
			qs = q.newQuestState(player);
			qs.setState(State.STARTED);
		}
		
		if (!qs.isCompleted())
		{
			// Take the quest specific items.
			if (itemIds != null)
			{
				for (int itemId : itemIds)
				{
					takeItems(player, itemId, -1);
				}
			}
			
			// Completes the quest.
			qs.exitQuest(false);
		}
	}
	
	/**
	 * Checks if a {@code Player} has an item with the specified {@code itemId}.<br>
	 * Deletes the item from their inventory if it is found.<br>
	 * The deletion occurs at the location of the provided {@code Npc}.
	 * @param player The {@code Player} whose inventory will be checked.
	 * @param itemId The unique ID of the item to remove.
	 * @param npc The {@code Npc} where the item should be destroyed.
	 */
	private void deleteIfExist(Player player, int itemId, Npc npc)
	{
		final Item item = player.getInventory().getItemByItemId(itemId);
		if (item != null)
		{
			player.destroyItem(ItemProcessType.DESTROY, item, npc, true);
		}
	}
	
	/**
	 * This is the main entry point for the {@code TerritoryManagers} class.<br>
	 * It initializes a new instance of the {@code TerritoryManagers} object.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new TerritoryManagers();
	}
}
