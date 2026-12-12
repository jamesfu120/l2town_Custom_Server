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
package ai.others.VillageMaster.GuildMaster;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.data.xml.ClassListData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.holders.player.SubClassHolder;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadManager;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Guild masters greet players and handle sub-class creation, change and replacement.<br>
 * Each master only offers the sub-classes of its own race and occupation group.
 * @author Mobius
 */
public class GuildMaster extends Script
{
	private static final Logger LOGGER = Logger.getLogger(GuildMaster.class.getName());
	
	// NPCs
	private static final Set<Integer> DARK_ELF_MASTERS = Set.of(30195, 30290, 30297, 30358, 30462, 30474, 30699, 30862, 30910, 31285, 31324, 31334, 31974, 32096, 32160);
	private static final Set<Integer> DWARF_MASTERS = Set.of(30498, 30499, 30503, 30504, 30511, 30512, 30520, 30525, 30594, 30595, 30676, 30677, 30685, 30687, 30845, 30847, 30894, 30897, 31269, 31272, 31314, 31317, 31958, 31961, 32092, 32093, 32157, 32158, 32171);
	public static final Set<Integer> FIGHTER_MASTERS = Set.of(30026, 30066, 30109, 30187, 30288, 30373, 30689, 30849, 30900, 31276, 31321, 31965, 32094, 32154);
	private static final Set<Integer> KAMAEL_MASTERS = Set.of(32139, 32140, 32145, 32146, 32191, 32193, 32196, 32199, 32202, 32205, 32206, 32209, 32210, 32213, 32214, 32217, 32218, 32221, 32222, 32225, 32226, 32229, 32230, 32233, 32234);
	private static final Set<Integer> MYSTIC_MASTERS = Set.of(30115, 30174, 30175, 30176, 30694, 30854, 31331, 31755, 31996, 32098, 32147);
	private static final Set<Integer> ORC_MASTERS = Set.of(30500, 30505, 30508, 30513, 30565, 30681, 30704, 30865, 30913, 31288, 31326, 31336, 31977, 32097, 32150);
	public static final Set<Integer> PRIEST_MASTERS = Set.of(30031, 30037, 30070, 30120, 30154, 30191, 30289, 30857, 30905, 31279, 31328, 31968, 32095, 32153);
	
	// Sub-classes
	private static final Set<PlayerClass> MAIN_SUBCLASS_SET;
	private static final Set<PlayerClass> NEVER_SUBCLASSED = EnumSet.of(PlayerClass.OVERLORD, PlayerClass.WARSMITH);
	private static final Set<PlayerClass> SUBCLASS_SET_1 = EnumSet.of(PlayerClass.DARK_AVENGER, PlayerClass.PALADIN, PlayerClass.TEMPLE_KNIGHT, PlayerClass.SHILLIEN_KNIGHT);
	private static final Set<PlayerClass> SUBCLASS_SET_2 = EnumSet.of(PlayerClass.TREASURE_HUNTER, PlayerClass.ABYSS_WALKER, PlayerClass.PLAINS_WALKER);
	private static final Set<PlayerClass> SUBCLASS_SET_3 = EnumSet.of(PlayerClass.HAWKEYE, PlayerClass.SILVER_RANGER, PlayerClass.PHANTOM_RANGER);
	private static final Set<PlayerClass> SUBCLASS_SET_4 = EnumSet.of(PlayerClass.WARLOCK, PlayerClass.ELEMENTAL_SUMMONER, PlayerClass.PHANTOM_SUMMONER);
	private static final Set<PlayerClass> SUBCLASS_SET_5 = EnumSet.of(PlayerClass.SORCERER, PlayerClass.SPELLSINGER, PlayerClass.SPELLHOWLER);
	private static final EnumMap<PlayerClass, Set<PlayerClass>> SUBCLASS_SET_MAP = new EnumMap<>(PlayerClass.class);
	static
	{
		final Set<PlayerClass> subclasses = new HashSet<>();
		for (Integer classId : CategoryData.getInstance().getCategoryByType(CategoryType.THIRD_CLASS_GROUP))
		{
			subclasses.add(PlayerClass.getPlayerClass(classId));
		}
		
		subclasses.removeAll(NEVER_SUBCLASSED);
		MAIN_SUBCLASS_SET = subclasses;
		SUBCLASS_SET_MAP.put(PlayerClass.DARK_AVENGER, SUBCLASS_SET_1);
		SUBCLASS_SET_MAP.put(PlayerClass.PALADIN, SUBCLASS_SET_1);
		SUBCLASS_SET_MAP.put(PlayerClass.TEMPLE_KNIGHT, SUBCLASS_SET_1);
		SUBCLASS_SET_MAP.put(PlayerClass.SHILLIEN_KNIGHT, SUBCLASS_SET_1);
		SUBCLASS_SET_MAP.put(PlayerClass.TREASURE_HUNTER, SUBCLASS_SET_2);
		SUBCLASS_SET_MAP.put(PlayerClass.ABYSS_WALKER, SUBCLASS_SET_2);
		SUBCLASS_SET_MAP.put(PlayerClass.PLAINS_WALKER, SUBCLASS_SET_2);
		SUBCLASS_SET_MAP.put(PlayerClass.HAWKEYE, SUBCLASS_SET_3);
		SUBCLASS_SET_MAP.put(PlayerClass.SILVER_RANGER, SUBCLASS_SET_3);
		SUBCLASS_SET_MAP.put(PlayerClass.PHANTOM_RANGER, SUBCLASS_SET_3);
		SUBCLASS_SET_MAP.put(PlayerClass.WARLOCK, SUBCLASS_SET_4);
		SUBCLASS_SET_MAP.put(PlayerClass.ELEMENTAL_SUMMONER, SUBCLASS_SET_4);
		SUBCLASS_SET_MAP.put(PlayerClass.PHANTOM_SUMMONER, SUBCLASS_SET_4);
		SUBCLASS_SET_MAP.put(PlayerClass.SORCERER, SUBCLASS_SET_5);
		SUBCLASS_SET_MAP.put(PlayerClass.SPELLSINGER, SUBCLASS_SET_5);
		SUBCLASS_SET_MAP.put(PlayerClass.SPELLHOWLER, SUBCLASS_SET_5);
	}
	
	private GuildMaster()
	{
		addFirstTalkId(DARK_ELF_MASTERS);
		addFirstTalkId(DWARF_MASTERS);
		addFirstTalkId(FIGHTER_MASTERS);
		addFirstTalkId(KAMAEL_MASTERS);
		addFirstTalkId(MYSTIC_MASTERS);
		addFirstTalkId(ORC_MASTERS);
		addFirstTalkId(PRIEST_MASTERS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.startsWith("Subclass"))
		{
			subclass(npc, player, event);
			return null;
		}
		
		return event.endsWith(".htm") ? event : null;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".htm";
	}
	
	/**
	 * Handles the sub-class menu and its add, change and replace actions.
	 * @param npc the guild master the player talks to
	 * @param player the player using the menu
	 * @param command the full {@code Subclass} command with its parameters
	 */
	private void subclass(Npc npc, Player player, String command)
	{
		// Subclasses may not be changed while a skill is in use.
		if (player.isCastingNow() || player.isAllSkillsDisabled())
		{
			player.sendPacket(SystemMessageId.SUBCLASSES_MAY_NOT_BE_CREATED_OR_CHANGED_WHILE_A_SKILL_IS_IN_USE);
			return;
		}
		
		if (OlympiadManager.getInstance().isRegisteredInComp(player))
		{
			OlympiadManager.getInstance().unRegisterNoble(player);
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
		
		// Subclasses may not be changed while a transformated state.
		if (player.getTransformation() != null)
		{
			html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_NoTransformed.htm");
			player.sendPacket(html);
			return;
		}
		
		// Subclasses may not be changed while a summon is active.
		if (player.hasSummon())
		{
			html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_NoSummon.htm");
			player.sendPacket(html);
			return;
		}
		
		// Subclasses may not be changed while you have exceeded your inventory limit.
		if (!player.isInventoryUnder90(true))
		{
			player.sendPacket(SystemMessageId.A_SUB_CLASS_CANNOT_BE_CREATED_OR_CHANGED_BECAUSE_YOU_HAVE_EXCEEDED_YOUR_INVENTORY_LIMIT);
			return;
		}
		
		// Subclasses may not be changed while a you are over your weight limit.
		if (player.getWeightPenalty() >= 3)
		{
			player.sendPacket(SystemMessageId.A_SUB_CLASS_CANNOT_BE_CREATED_OR_CHANGED_WHILE_YOU_ARE_OVER_YOUR_WEIGHT_LIMIT);
			return;
		}
		
		int cmdChoice = 0;
		int paramOne = 0;
		int paramTwo = 0;
		try
		{
			cmdChoice = Integer.parseInt(command.substring(9, 10).trim());
			final int commandLength = command.length();
			int endIndex = command.indexOf(' ', 11);
			if (endIndex == -1)
			{
				endIndex = commandLength;
			}
			
			if (commandLength > 11)
			{
				paramOne = Integer.parseInt(command.substring(11, endIndex).trim());
				if (commandLength > endIndex)
				{
					paramTwo = Integer.parseInt(command.substring(endIndex).trim());
				}
			}
		}
		catch (Exception nfe)
		{
			LOGGER.warning(GuildMaster.class.getName() + ": Wrong numeric values for command " + command);
		}
		
		Set<PlayerClass> subsAvailable = null;
		switch (cmdChoice)
		{
			case 0: // Subclass change menu
			{
				html.setFile(player, getSubClassMenu(npc, player.getRace()));
				break;
			}
			case 1: // Add Subclass - Initial
			{
				// Avoid giving player an option to add a new sub class, if they have max sub-classes already.
				if (player.getTotalSubClasses() >= PlayerConfig.MAX_SUBCLASS)
				{
					html.setFile(player, getSubClassFail(npc));
					break;
				}
				
				subsAvailable = getAvailableSubClasses(npc, player);
				if ((subsAvailable != null) && !subsAvailable.isEmpty())
				{
					html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_Add.htm");
					final StringBuilder content1 = new StringBuilder(200);
					for (PlayerClass subClass : subsAvailable)
					{
						final int subClassId = subClass.getId();
						final String className = ClassListData.getInstance().getClass(subClassId).getClassName();
						content1.append("<a action=\"bypass Script GuildMaster Subclass 4 " + subClassId + "\" msg=\"1268;" + className + "\">" + className + "</a><br>");
					}
					
					html.replace("%list%", content1.toString());
				}
				else
				{
					final Race race = player.getRace();
					if ((race == Race.ELF) || (race == Race.DARK_ELF))
					{
						html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_Fail_Elves.htm");
						player.sendPacket(html);
					}
					else if (race == Race.KAMAEL)
					{
						html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_Fail_Kamael.htm");
						player.sendPacket(html);
					}
					else
					{
						// TODO: Retail message
						player.sendMessage("There are no sub classes available at this time.");
					}
					return;
				}
				break;
			}
			case 2: // Change Class - Initial
			{
				if (player.getSubClasses().isEmpty())
				{
					html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ChangeNo.htm");
				}
				else
				{
					final StringBuilder content2 = new StringBuilder(200);
					final int baseClass = player.getBaseClass();
					if (checkVillageMaster(npc, baseClass))
					{
						content2.append("<a action=\"bypass -h Script GuildMaster Subclass 5 0\">" + ClassListData.getInstance().getClass(baseClass).getClassName() + "</a><br>");
					}
					
					for (Iterator<SubClassHolder> subList = iterSubClasses(player); subList.hasNext();)
					{
						final SubClassHolder subClass = subList.next();
						if (checkVillageMaster(npc, subClass.getPlayerClass()))
						{
							content2.append("<a action=\"bypass -h Script GuildMaster Subclass 5 " + subClass.getClassIndex() + "\">" + ClassListData.getInstance().getClass(subClass.getId()).getClassName() + "</a><br>");
						}
					}
					
					if (!content2.isEmpty())
					{
						html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_Change.htm");
						html.replace("%list%", content2.toString());
					}
					else
					{
						html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ChangeNotFound.htm");
					}
				}
				break;
			}
			case 3: // Change/Cancel Subclass - Initial
			{
				final Map<Integer, SubClassHolder> subClasses = player.getSubClasses();
				if ((subClasses == null) || subClasses.isEmpty())
				{
					html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ModifyEmpty.htm");
					break;
				}
				
				// Custom value.
				if (player.getTotalSubClasses() > 3)
				{
					html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ModifyCustom.htm");
					final StringBuilder content3 = new StringBuilder(200);
					int classIndex = 1;
					for (Iterator<SubClassHolder> subList = iterSubClasses(player); subList.hasNext();)
					{
						final SubClassHolder subClass = subList.next();
						content3.append("Sub-class " + classIndex++ + "<br><a action=\"bypass -h Script GuildMaster Subclass 6 " + subClass.getClassIndex() + "\">" + ClassListData.getInstance().getClass(subClass.getId()).getClassName() + "</a><br>");
					}
					
					html.replace("%list%", content3.toString());
				}
				else
				{
					// Retail html contain only 3 subclasses.
					html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_Modify.htm");
					if (subClasses.containsKey(1))
					{
						html.replace("%sub1%", ClassListData.getInstance().getClass(subClasses.get(1).getId()).getClassName());
					}
					else
					{
						html.replace("<a action=\"bypass Script GuildMaster Subclass 6 1\">%sub1%</a><br>", "");
					}
					
					if (subClasses.containsKey(2))
					{
						html.replace("%sub2%", ClassListData.getInstance().getClass(subClasses.get(2).getId()).getClassName());
					}
					else
					{
						html.replace("<a action=\"bypass Script GuildMaster Subclass 6 2\">%sub2%</a><br>", "");
					}
					
					if (subClasses.containsKey(3))
					{
						html.replace("%sub3%", ClassListData.getInstance().getClass(subClasses.get(3).getId()).getClassName());
					}
					else
					{
						html.replace("<a action=\"bypass Script GuildMaster Subclass 6 3\">%sub3%</a><br>", "");
					}
				}
				break;
			}
			case 4: // Add Subclass - Action (Subclass 4 x[x])
			{
				/**
				 * If the character is less than level 75 on any of their previously chosen classes then disallow them to change to their most recently added sub-class choice.
				 */
				if (!player.getClient().getFloodProtectors().canChangeSubclass())
				{
					return;
				}
				
				boolean allowAddition = true;
				if (player.getTotalSubClasses() >= PlayerConfig.MAX_SUBCLASS)
				{
					allowAddition = false;
				}
				
				if (player.getLevel() < 75)
				{
					allowAddition = false;
				}
				
				if (allowAddition && !player.getSubClasses().isEmpty())
				{
					for (Iterator<SubClassHolder> subList = iterSubClasses(player); subList.hasNext();)
					{
						final SubClassHolder subClass = subList.next();
						if (subClass.getLevel() < 75)
						{
							allowAddition = false;
							break;
						}
					}
				}
				
				/**
				 * If quest checking is enabled, verify if the character has completed the Mimir's Elixir (Path to Subclass) and Fate's Whisper (A Grade Weapon) quests by checking for instances of their unique reward items. If they both exist, remove both unique items and continue with adding the sub-class.
				 */
				if (allowAddition && !PlayerConfig.ALT_GAME_SUBCLASS_WITHOUT_QUESTS)
				{
					allowAddition = checkQuests(npc, player);
				}
				
				if (allowAddition && isValidNewSubClass(npc, player, paramOne))
				{
					if (!player.addSubClass(paramOne, player.getTotalSubClasses() + 1))
					{
						return;
					}
					
					player.setActiveClass(player.getTotalSubClasses());
					
					html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_AddOk.htm");
					player.sendPacket(SystemMessageId.THE_NEW_SUBCLASS_HAS_BEEN_ADDED); // Subclass added.
				}
				else
				{
					html.setFile(player, getSubClassFail(npc));
				}
				break;
			}
			case 5: // Change Class - Action
			{
				/**
				 * If the character is less than level 75 on any of their previously chosen classes then disallow them to change to their most recently added sub-class choice. Note: paramOne = classIndex
				 */
				if (!player.getClient().getFloodProtectors().canChangeSubclass())
				{
					return;
				}
				
				if (player.getClassIndex() == paramOne)
				{
					html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_Current.htm");
					break;
				}
				
				if (paramOne == 0)
				{
					if (!checkVillageMaster(npc, player.getBaseClass()))
					{
						return;
					}
				}
				else
				{
					try
					{
						if (!checkVillageMaster(npc, player.getSubClasses().get(paramOne).getPlayerClass()))
						{
							return;
						}
					}
					catch (NullPointerException e)
					{
						return;
					}
				}
				
				player.setActiveClass(paramOne);
				player.sendPacket(SystemMessageId.YOU_HAVE_SUCCESSFULLY_SWITCHED_TO_YOUR_SUBCLASS); // Transfer completed.
				return;
			}
			case 6: // Change/Cancel Subclass - Choice
			{
				// Validity check.
				if ((paramOne < 1) || (paramOne > PlayerConfig.MAX_SUBCLASS))
				{
					return;
				}
				
				subsAvailable = getAvailableSubClasses(npc, player);
				
				// Another validity check.
				if ((subsAvailable == null) || subsAvailable.isEmpty())
				{
					// TODO: Retail message
					player.sendMessage("There are no sub classes available at this time.");
					return;
				}
				
				final StringBuilder content6 = new StringBuilder(200);
				for (PlayerClass subClass : subsAvailable)
				{
					final int subClassId = subClass.getId();
					content6.append("<a action=\"bypass Script GuildMaster Subclass 7 " + paramOne + " " + subClassId + "\" msg=\"1445;\">" + ClassListData.getInstance().getClass(subClassId).getClassName() + "</a><br>");
				}
				
				switch (paramOne)
				{
					case 1:
					{
						html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ModifyChoice1.htm");
						break;
					}
					case 2:
					{
						html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ModifyChoice2.htm");
						break;
					}
					case 3:
					{
						html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ModifyChoice3.htm");
						break;
					}
					default:
					{
						html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ModifyChoice.htm");
						break;
					}
				}
				
				html.replace("%list%", content6.toString());
				break;
			}
			case 7: // Change Subclass - Action
			{
				/**
				 * Warning: the information about this subclass will be removed from the subclass list even if false!
				 */
				if (!player.getClient().getFloodProtectors().canChangeSubclass())
				{
					return;
				}
				
				if (!isValidNewSubClass(npc, player, paramTwo))
				{
					return;
				}
				
				if (player.modifySubClass(paramOne, paramTwo))
				{
					player.abortCast();
					player.stopAllEffectsExceptThoseThatLastThroughDeath(); // All effects from old subclass stopped!
					player.stopAllEffectsNotStayOnSubclassChange();
					player.getCubicList().stopAll();
					player.setActiveClass(paramOne);
					
					html.setFile(player, "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_ModifyOk.htm");
					html.replace("%name%", ClassListData.getInstance().getClass(paramTwo).getClassName());
					player.sendPacket(SystemMessageId.THE_NEW_SUBCLASS_HAS_BEEN_ADDED); // Subclass added.
				}
				else
				{
					/**
					 * This isn't good! modifySubClass() removed subclass from memory we must update _classIndex! Else IndexOutOfBoundsException can turn up some place down the line along with other seemingly unrelated problems.
					 */
					player.setActiveClass(0); // Also updates _classIndex plus switching _classid to baseclass.
					player.sendMessage("The sub class could not be added, you have been reverted to your base class.");
					return;
				}
				break;
			}
			default:
			{
				break;
			}
		}
		
		html.replace("%objectId%", String.valueOf(npc.getObjectId()));
		player.sendPacket(html);
	}
	
	/**
	 * Returns the file path for the subclass selection menu.<br>
	 * Kamael masters only serve Kamael, every other master serves every race but Kamael.
	 * @param npc the guild master
	 * @param race the {@code Race} of the character
	 * @return a {@code String} representing the HTML path
	 */
	private String getSubClassMenu(Npc npc, Race race)
	{
		if (KAMAEL_MASTERS.contains(npc.getId()))
		{
			if (PlayerConfig.ALT_GAME_SUBCLASS_EVERYWHERE || (race == Race.KAMAEL))
			{
				return "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass.htm";
			}
			
			return "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_NoKamael.htm";
		}
		
		if (PlayerConfig.ALT_GAME_SUBCLASS_EVERYWHERE || (race != Race.KAMAEL))
		{
			return "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass.htm";
		}
		
		return "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_NoOther.htm";
	}
	
	/**
	 * Returns the file path for the subclass failure message.
	 * @param npc the guild master
	 * @return the {@code String} path to the HTML template
	 */
	private String getSubClassFail(Npc npc)
	{
		if (KAMAEL_MASTERS.contains(npc.getId()))
		{
			return "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_Fail_Kamael.htm";
		}
		
		return "data/scripts/ai/others/VillageMaster/GuildMaster/SubClass_Fail.htm";
	}
	
	/**
	 * Verifies if a {@code Player} is allowed to access sub-classes.<br>
	 * Noble players are granted immediate access.<br>
	 * Non-noble players must complete Fate's Whisper and, for Kamael masters, Seeds of Chaos or, for every other master, Mimir's Elixir.
	 * @param npc the guild master
	 * @param player the {@code Player} to check
	 * @return {@code true} if the requirements are met, {@code false} otherwise
	 */
	private boolean checkQuests(Npc npc, Player player)
	{
		// Noble players can add Sub-Classes without quests.
		if (player.isNoble())
		{
			return true;
		}
		
		QuestState qs = player.getQuestState("Q00234_FatesWhisper");
		if ((qs == null) || !qs.isCompleted())
		{
			return false;
		}
		
		qs = player.getQuestState(KAMAEL_MASTERS.contains(npc.getId()) ? "Q00236_SeedsOfChaos" : "Q00235_MimirsElixir");
		if ((qs == null) || !qs.isCompleted())
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Determines which subclasses a player is eligible to choose.<br>
	 * This method filters out already selected classes and handles restrictions based on the base class.<br>
	 * It also applies race-based limitations depending on the guild master.
	 * @param npc the guild master
	 * @param player the {@code Player} object used to check current status and requirements
	 * @return a {@code Set} of available {@code PlayerClass} options for the player
	 */
	private Set<PlayerClass> getAvailableSubClasses(Npc npc, Player player)
	{
		// Get player base class.
		final int currentBaseId = player.getBaseClass();
		final PlayerClass baseCID = PlayerClass.getPlayerClass(currentBaseId);
		
		// We need 2nd occupation ID.
		final int baseClassId;
		if (baseCID.level() > 2)
		{
			baseClassId = baseCID.getParent().getId();
		}
		else
		{
			baseClassId = currentBaseId;
		}
		
		/**
		 * If the race of your main class is Elf or Dark Elf, you may not select each class as a subclass to the other class. If the race of your main class is Kamael, you may not subclass any other race If the race of your main class is NOT Kamael, you may not subclass any Kamael class You may not select Overlord and Warsmith class as a subclass. You may not select a similar class as the subclass. The occupations classified as similar classes are as follows: Treasure Hunter, Plainswalker and Abyss Walker Hawkeye, Silver Ranger and Phantom Ranger Paladin, Dark Avenger, Temple Knight and Shillien Knight Warlocks, Elemental Summoner and Phantom Summoner Elder and Shillien Elder Swordsinger and Bladedancer Sorcerer, Spellsinger and Spellhowler Also, Kamael have a special, hidden 4 subclass, the inspector, which can only be taken if you have already completed the other two Kamael subclasses
		 */
		final Set<PlayerClass> availSubs = getSubclasses(player, baseClassId);
		if ((availSubs != null) && !availSubs.isEmpty())
		{
			for (Iterator<PlayerClass> availSub = availSubs.iterator(); availSub.hasNext();)
			{
				final PlayerClass pclass = availSub.next();
				
				// Check for the village master.
				if (!checkVillageMaster(npc, pclass))
				{
					availSub.remove();
					continue;
				}
				
				// Scan for already used subclasses.
				final PlayerClass cid = PlayerClass.getPlayerClass(pclass.getId());
				SubClassHolder prevSubClass;
				PlayerClass subClassId;
				for (Iterator<SubClassHolder> subList = iterSubClasses(player); subList.hasNext();)
				{
					prevSubClass = subList.next();
					subClassId = PlayerClass.getPlayerClass(prevSubClass.getId());
					if (subClassId.equalsOrChildOf(cid))
					{
						availSub.remove();
						break;
					}
				}
			}
		}
		
		return availSubs;
	}
	
	/**
	 * Retrieves the list of available subclasses for a specific class ID.<br>
	 * This method filters out classes based on race restrictions and current player status.<br>
	 * It ensures that the returned set contains only valid options for the given {@code Player}.
	 * @param player the {@code Player} object to check for requirements
	 * @param classId the unique identifier of the base class
	 * @return a {@code Set} of available {@code PlayerClass} subclasses
	 */
	private Set<PlayerClass> getSubclasses(Player player, int classId)
	{
		Set<PlayerClass> subclasses = null;
		final PlayerClass pClass = PlayerClass.getPlayerClass(classId);
		if (CategoryData.getInstance().isInCategory(CategoryType.THIRD_CLASS_GROUP, classId) || (CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, classId)))
		{
			subclasses = EnumSet.copyOf(MAIN_SUBCLASS_SET);
			subclasses.remove(pClass);
			
			if (player.getRace() == Race.KAMAEL)
			{
				for (PlayerClass cid : PlayerClass.values())
				{
					if (cid.getRace() != Race.KAMAEL)
					{
						subclasses.remove(cid);
					}
				}
				
				if (player.getAppearance().isFemale())
				{
					subclasses.remove(PlayerClass.MALE_SOULBREAKER);
				}
				else
				{
					subclasses.remove(PlayerClass.FEMALE_SOULBREAKER);
				}
				
				final Map<Integer, SubClassHolder> subClasses = player.getSubClasses();
				if (!subClasses.containsKey(2) || (subClasses.get(2).getLevel() < 75))
				{
					subclasses.remove(PlayerClass.INSPECTOR);
				}
			}
			else
			{
				final Race race = player.getRace();
				if (race == Race.ELF)
				{
					for (PlayerClass cid : PlayerClass.values())
					{
						if (cid.getRace() == Race.DARK_ELF)
						{
							subclasses.remove(cid);
						}
					}
				}
				else if (race == Race.DARK_ELF)
				{
					for (PlayerClass cid : PlayerClass.values())
					{
						if (cid.getRace() == Race.ELF)
						{
							subclasses.remove(cid);
						}
					}
				}
				
				for (PlayerClass cid : PlayerClass.values())
				{
					if (cid.getRace() == Race.KAMAEL)
					{
						subclasses.remove(cid);
					}
				}
			}
			
			final Set<PlayerClass> unavailableClasses = SUBCLASS_SET_MAP.get(pClass);
			if (unavailableClasses != null)
			{
				subclasses.removeAll(unavailableClasses);
			}
		}
		
		if (subclasses != null)
		{
			final PlayerClass currClassId = player.getPlayerClass();
			for (PlayerClass tempClass : subclasses)
			{
				if (currClassId.equalsOrChildOf(tempClass))
				{
					subclasses.remove(tempClass);
				}
			}
		}
		
		return subclasses;
	}
	
	/**
	 * Checks if a player can transition to a specific subclass.<br>
	 * It verifies that the new class is not already owned by the player.<br>
	 * It also ensures the player meets the requirements for the base class.
	 * @param npc the guild master
	 * @param player the {@code Player} object to check
	 * @param classId the unique identifier of the target subclass
	 * @return {@code true} if the transition is valid, otherwise {@code false}
	 */
	private boolean isValidNewSubClass(Npc npc, Player player, int classId)
	{
		if (!checkVillageMaster(npc, classId))
		{
			return false;
		}
		
		final PlayerClass cid = PlayerClass.getPlayerClass(classId);
		SubClassHolder sub;
		PlayerClass subClassId;
		for (Iterator<SubClassHolder> subList = iterSubClasses(player); subList.hasNext();)
		{
			sub = subList.next();
			subClassId = PlayerClass.getPlayerClass(sub.getId());
			if (subClassId.equalsOrChildOf(cid))
			{
				return false;
			}
		}
		
		// Get player base class.
		final int currentBaseId = player.getBaseClass();
		final PlayerClass baseCID = PlayerClass.getPlayerClass(currentBaseId);
		
		// We need 2nd occupation ID.
		final int baseClassId;
		if (baseCID.level() > 2)
		{
			baseClassId = baseCID.getParent().getId();
		}
		else
		{
			baseClassId = currentBaseId;
		}
		
		final Set<PlayerClass> availSubs = getSubclasses(player, baseClassId);
		if ((availSubs == null) || availSubs.isEmpty())
		{
			return false;
		}
		
		boolean found = false;
		for (PlayerClass pclass : availSubs)
		{
			if (pclass.getId() == classId)
			{
				found = true;
				break;
			}
		}
		
		return found;
	}
	
	/**
	 * Checks if the guild master can teach the given class.
	 * @param npc the guild master
	 * @param classId the unique identifier for the class
	 * @return {@code true} if the master serves this class, {@code false} otherwise
	 */
	public static boolean checkVillageMaster(Npc npc, int classId)
	{
		return checkVillageMaster(npc, PlayerClass.getPlayerClass(classId));
	}
	
	/**
	 * Checks if the guild master can teach the given class.<br>
	 * Each master only serves its own race and, for Human and Elf masters, its own occupation group.<br>
	 * It returns {@code true} for every class if global settings allow it.
	 * @param npc the guild master
	 * @param pclass the {@code PlayerClass} to check
	 * @return {@code true} if the master serves this class, {@code false} otherwise
	 */
	private static boolean checkVillageMaster(Npc npc, PlayerClass pclass)
	{
		if (PlayerConfig.ALT_GAME_SUBCLASS_EVERYWHERE)
		{
			return true;
		}
		
		final int npcId = npc.getId();
		if (DARK_ELF_MASTERS.contains(npcId))
		{
			return (pclass != null) && (pclass.getRace() == Race.DARK_ELF);
		}
		
		if (DWARF_MASTERS.contains(npcId))
		{
			return (pclass != null) && (pclass.getRace() == Race.DWARF);
		}
		
		if (KAMAEL_MASTERS.contains(npcId))
		{
			return (pclass != null) && (pclass.getRace() == Race.KAMAEL);
		}
		
		if (ORC_MASTERS.contains(npcId))
		{
			return (pclass != null) && (pclass.getRace() == Race.ORC);
		}
		
		final CategoryType teachType;
		if (FIGHTER_MASTERS.contains(npcId))
		{
			teachType = CategoryType.FIGHTER_GROUP;
		}
		else if (MYSTIC_MASTERS.contains(npcId))
		{
			teachType = CategoryType.MAGE_GROUP;
		}
		else if (PRIEST_MASTERS.contains(npcId))
		{
			teachType = CategoryType.CLERIC_GROUP;
		}
		else
		{
			return true;
		}
		
		if (pclass == null)
		{
			return false;
		}
		
		final Race race = pclass.getRace();
		return ((race == Race.HUMAN) || (race == Race.ELF)) && CategoryData.getInstance().isInCategory(teachType, pclass.getId());
	}
	
	/**
	 * Retrieves an iterator for the sub-classes of a specific player.
	 * @param player the {@code Player} whose sub-classes are being retrieved
	 * @return an {@code Iterator} containing the {@code SubClassHolder} values
	 */
	private static Iterator<SubClassHolder> iterSubClasses(Player player)
	{
		return player.getSubClasses().values().iterator();
	}
	
	public static void main(String[] args)
	{
		new GuildMaster();
	}
}
