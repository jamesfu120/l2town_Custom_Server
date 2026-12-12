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
package org.l2jmobius.gameserver.entity.actor.instance;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.StringTokenizer;

import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.custom.SchemeBufferConfig;
import org.l2jmobius.gameserver.data.SchemeBufferTable;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.actor.holders.npc.BuffSkillHolder;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.util.HtmlUtil;

/**
 * This class handles the {@code SchemeBuffer} NPC functionality for managing and casting player schemes.<br>
 * It allows players to create, edit, and delete schemes while providing manual skill casting by category.<br>
 * The handler also supports applying class-based auto-buffs using predefined groups.
 * @author Mobius, BazookaRpm
 */
public class SchemeBuffer extends Npc
{
	// Constants.
	private static final int PAGE_LIMIT = 6;
	private static final int SCHEME_NAME_MAX_LENGTH = 14;
	private static final int TYPES_PER_ROW = 4;
	
	// UI widths (avoid overflow with scrollbars).
	private static final int UI_WIDTH = 256;
	private static final int UI_HALF_WIDTH = UI_WIDTH / 2; // 128.
	private static final int ICON_COL_WIDTH = 40;
	private static final int BTN_COL_WIDTH = 32;
	private static final int NAME_COL_WIDTH = UI_WIDTH - ICON_COL_WIDTH - BTN_COL_WIDTH; // 184.
	private static final int FOOTER_SIDE_WIDTH = 70;
	private static final int PAGE_CENTER_WIDTH = UI_WIDTH - (FOOTER_SIDE_WIDTH * 2); // 116.
	
	/**
	 * Creates a new {@code SchemeBuffer} instance using the provided template.<br>
	 * This constructor initializes the handler with data from an {@code NpcTemplate}.
	 * @param template The {@code NpcTemplate} used to initialize this object.
	 */
	public SchemeBuffer(NpcTemplate template)
	{
		super(template);
	}
	
	/**
	 * Processes bypass commands sent by the player.<br>
	 * This method handles various actions such as creating, editing, and deleting schemes.<br>
	 * It also manages manual buff casting and automated scheme execution.
	 * @param player The {@code Player} who sent the command.
	 * @param commandValue The string containing the command to execute.
	 */
	@Override
	public void onBypassFeedback(Player player, String commandValue)
	{
		if ((player == null) || (commandValue == null) || commandValue.isEmpty())
		{
			return;
		}
		
		final SchemeBufferTable schemeBufferTable = SchemeBufferTable.getInstance();
		final SkillData skillData = SkillData.getInstance();
		
		final StringTokenizer tokenizer = new StringTokenizer(commandValue.replace("createscheme ", "createscheme;"), ";");
		if (!tokenizer.hasMoreTokens())
		{
			return;
		}
		
		final String currentCommand = tokenizer.nextToken();
		
		if (currentCommand.startsWith("menu"))
		{
			showMainMenu(player);
			return;
		}
		else if (currentCommand.startsWith("cleanup"))
		{
			player.stopAllEffects();
			
			final Summon summon = player.getSummon();
			if (summon != null)
			{
				summon.stopAllEffects();
			}
			
			showMainMenu(player);
			return;
		}
		else if (currentCommand.startsWith("heal"))
		{
			player.setCurrentHpMp(player.getMaxHp(), player.getMaxMp());
			player.setCurrentCp(player.getMaxCp());
			
			final Summon summon = player.getSummon();
			if (summon != null)
			{
				summon.setCurrentHpMp(summon.getMaxHp(), summon.getMaxMp());
			}
			
			showMainMenu(player);
			return;
		}
		else if (currentCommand.startsWith("support"))
		{
			showGiveBuffsWindow(player);
			return;
		}
		else if (currentCommand.startsWith("givebuffs"))
		{
			if (!tokenizer.hasMoreTokens())
			{
				return;
			}
			
			final String schemeName = tokenizer.nextToken();
			
			// Compatibility: keep consuming the bypass cost token, but never trust it.
			if (tokenizer.hasMoreTokens())
			{
				tokenizer.nextToken();
			}
			
			final int playerId = player.getObjectId();
			final Map<String, List<Integer>> playerSchemes = schemeBufferTable.getPlayerSchemes(playerId);
			if ((playerSchemes == null) || !playerSchemes.containsKey(schemeName))
			{
				player.sendMessage("Invalid scheme name: " + schemeName + ".");
				showGiveBuffsWindow(player);
				return;
			}
			
			final List<Integer> scheme = schemeBufferTable.getScheme(playerId, schemeName);
			final int cost = getFee(scheme);
			
			Creature target = player;
			if (tokenizer.hasMoreTokens() && "pet".equalsIgnoreCase(tokenizer.nextToken()))
			{
				target = player.getSummon();
			}
			
			if (target == null)
			{
				player.sendMessage("You don't have a pet.");
				return;
			}
			
			if ((cost == 0) || ((SchemeBufferConfig.BUFFER_ITEM_ID == 57) && player.reduceAdena(ItemProcessType.FEE, cost, this, true)) || ((SchemeBufferConfig.BUFFER_ITEM_ID != 57) && player.destroyItemByItemId(ItemProcessType.FEE, SchemeBufferConfig.BUFFER_ITEM_ID, cost, player, true)))
			{
				for (int skillId : scheme)
				{
					final BuffSkillHolder holder = schemeBufferTable.getAvailableBuff(skillId);
					if (holder == null)
					{
						continue;
					}
					
					final Skill skill = skillData.getSkill(skillId, holder.getLevel());
					if (skill != null)
					{
						skill.applyEffects(this, target);
					}
				}
			}
			return;
		}
		else if (currentCommand.startsWith("editschemes"))
		{
			if (tokenizer.countTokens() < 3)
			{
				return;
			}
			
			final String groupType = tokenizer.nextToken();
			final String schemeName = tokenizer.nextToken();
			
			final Integer page = parseUnsignedInt(tokenizer.nextToken());
			if (page == null)
			{
				return;
			}
			
			showEditSchemeWindow(player, groupType, schemeName, page);
			return;
		}
		else if (currentCommand.startsWith("skill"))
		{
			if (tokenizer.countTokens() < 4)
			{
				return;
			}
			
			final String groupType = tokenizer.nextToken();
			final String schemeName = tokenizer.nextToken();
			
			final Integer skillId = parseUnsignedInt(tokenizer.nextToken());
			final Integer page = parseUnsignedInt(tokenizer.nextToken());
			if ((skillId == null) || (page == null))
			{
				return;
			}
			
			final int playerId = player.getObjectId();
			final Map<String, List<Integer>> playerSchemes = schemeBufferTable.getPlayerSchemes(playerId);
			if ((playerSchemes == null) || !playerSchemes.containsKey(schemeName))
			{
				player.sendMessage("Invalid scheme name: " + schemeName + ".");
				showGiveBuffsWindow(player);
				return;
			}
			
			final List<Integer> schemeSkills = schemeBufferTable.getScheme(playerId, schemeName);
			
			if (currentCommand.startsWith("skillselect") && !schemeName.equalsIgnoreCase("none"))
			{
				final Skill skill = skillData.getSkill(skillId, 1);
				if (skill == null)
				{
					showEditSchemeWindow(player, groupType, schemeName, page);
					return;
				}
				
				if (skill.isDance())
				{
					if (getCountOf(schemeSkills, true) < PlayerConfig.DANCES_MAX_AMOUNT)
					{
						if (!schemeSkills.contains(skillId))
						{
							schemeBufferTable.addSkillToScheme(playerId, schemeName, skillId);
						}
					}
					else
					{
						player.sendMessage("This scheme has reached the maximum amount of dances/songs.");
					}
				}
				else
				{
					if (getCountOf(schemeSkills, false) < player.getStat().getMaxBuffCount())
					{
						if (!schemeSkills.contains(skillId))
						{
							schemeBufferTable.addSkillToScheme(playerId, schemeName, skillId);
						}
					}
					else
					{
						player.sendMessage("This scheme has reached the maximum amount of buffs.");
					}
				}
			}
			else if (currentCommand.startsWith("skillunselect"))
			{
				schemeBufferTable.removeSkillFromScheme(playerId, schemeName, skillId);
			}
			
			showEditSchemeWindow(player, groupType, schemeName, page);
			return;
		}
		else if (currentCommand.startsWith("createscheme"))
		{
			if (!tokenizer.hasMoreTokens())
			{
				player.sendMessage("Scheme's name must contain up to " + SCHEME_NAME_MAX_LENGTH + " chars.");
				return;
			}
			
			final String schemeName = tokenizer.nextToken().trim();
			if (schemeName.isEmpty() || (schemeName.length() > SCHEME_NAME_MAX_LENGTH))
			{
				player.sendMessage("Scheme's name must contain up to " + SCHEME_NAME_MAX_LENGTH + " chars.");
				return;
			}
			
			final String normalized = schemeName.replace(" ", "").replace(".", "").replace(",", "").replace("-", "").replace("+", "").replace("!", "").replace("?", "");
			if (!StringUtil.isAlphaNumeric(normalized))
			{
				player.sendMessage("Please use plain alphanumeric characters.");
				return;
			}
			
			final int playerId = player.getObjectId();
			final Map<String, List<Integer>> playerSchemes = schemeBufferTable.getPlayerSchemes(playerId);
			if (playerSchemes != null)
			{
				if (playerSchemes.size() >= SchemeBufferConfig.BUFFER_MAX_SCHEMES)
				{
					player.sendMessage("Maximum schemes amount is already reached.");
					return;
				}
				if (playerSchemes.containsKey(schemeName))
				{
					player.sendMessage("The scheme name already exists: " + schemeName + ".");
					return;
				}
			}
			
			schemeBufferTable.setScheme(playerId, schemeName, new ArrayList<>());
			showGiveBuffsWindow(player);
			return;
		}
		else if (currentCommand.startsWith("deletescheme"))
		{
			if (!tokenizer.hasMoreTokens())
			{
				player.sendMessage("This scheme name is invalid.");
				showGiveBuffsWindow(player);
				return;
			}
			
			final String schemeName = tokenizer.nextToken();
			schemeBufferTable.deleteScheme(player.getObjectId(), schemeName);
			showGiveBuffsWindow(player);
			return;
		}
		else if (currentCommand.startsWith("manual"))
		{
			final String category = tokenizer.hasMoreTokens() ? tokenizer.nextToken() : "Buffs";
			
			int page = 1;
			if (tokenizer.hasMoreTokens())
			{
				final Integer parsed = parseUnsignedInt(tokenizer.nextToken());
				if (parsed == null)
				{
					showMainMenu(player);
					return;
				}
				page = parsed;
			}
			
			final String targetType = tokenizer.hasMoreTokens() ? tokenizer.nextToken() : "me";
			showManualWindow(player, category, page, targetType);
			return;
		}
		else if (currentCommand.startsWith("castbuff"))
		{
			if (tokenizer.countTokens() < 4)
			{
				return;
			}
			
			final Integer skillId = parseUnsignedInt(tokenizer.nextToken());
			final String category = tokenizer.nextToken();
			final Integer page = parseUnsignedInt(tokenizer.nextToken());
			final String targetType = tokenizer.nextToken();
			if ((skillId == null) || (page == null))
			{
				return;
			}
			
			final Creature target = "pet".equalsIgnoreCase(targetType) ? player.getSummon() : player;
			if (target == null)
			{
				player.sendMessage("You don't have a pet.");
				showManualWindow(player, category, page, targetType);
				return;
			}
			
			final BuffSkillHolder holder = schemeBufferTable.getAvailableBuff(category, skillId);
			if (holder != null)
			{
				final Skill skill = skillData.getSkill(skillId, holder.getLevel());
				if (skill != null)
				{
					skill.applyEffects(this, target);
				}
			}
			
			showManualWindow(player, category, page, targetType);
			return;
		}
		else if (currentCommand.startsWith("autobuff"))
		{
			final String targetType = tokenizer.hasMoreTokens() ? tokenizer.nextToken() : "me";
			applyAutoBuff(player, targetType);
			return;
		}
		
		super.onBypassFeedback(player, commandValue);
	}
	
	/**
	 * Constructs the file path for a specific NPC HTML page.<br>
	 * It combines the {@code npcId} and {@code value} to build a unique filename.
	 * @param npcId The unique identifier of the NPC.
	 * @param value The page index or modifier for the HTML.
	 * @return A {@code String} representing the full path to the .htm file.
	 */
	@Override
	public String getHtmlPath(int npcId, int value)
	{
		return "data/html/mods/SchemeBuffer/" + ((value == 0) ? Integer.toString(npcId) : (npcId + "-" + value)) + ".htm";
	}
	
	/**
	 * Displays the main menu interface to the specified player.<br>
	 * It sends an {@code NpcHtmlMessage} containing the correct HTML path.<br>
	 * The message replaces the {@code %objectId%} placeholder with the actual ID.
	 * @param player The {@code Player} who will view the menu.
	 */
	private void showMainMenu(Player player)
	{
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		html.setFile(player, getHtmlPath(getId(), 0));
		html.replace("%objectId%", objectId);
		player.sendPacket(html);
	}
	
	/**
	 * Displays the buff schemes window to the player.<br>
	 * It lists all defined schemes with their skill counts and costs.<br>
	 * The window provides options to use, edit, or delete each scheme.
	 * @param player The {@code Player} who will view the window.
	 */
	private void showGiveBuffsWindow(Player player)
	{
		final StringBuilder htmlBuilder = new StringBuilder(200);
		final Map<String, List<Integer>> playerSchemes = SchemeBufferTable.getInstance().getPlayerSchemes(player.getObjectId());
		
		if ((playerSchemes == null) || playerSchemes.isEmpty())
		{
			htmlBuilder.append("<font color=\"LEVEL\">You haven't defined any scheme.</font>");
		}
		else
		{
			for (Entry<String, List<Integer>> scheme : playerSchemes.entrySet())
			{
				final String schemeName = scheme.getKey();
				final List<Integer> schemeSkills = scheme.getValue();
				final int cost = getFee(schemeSkills);
				htmlBuilder.append("<font color=\"LEVEL\">").append(schemeName).append(" [").append(schemeSkills.size()).append(" skill(s)]").append((cost > 0) ? (" - cost: " + NumberFormat.getInstance(Locale.ENGLISH).format(cost)) : "").append("</font><br1>");
				
				htmlBuilder.append("<a action=\"bypass -h npc_%objectId%_givebuffs;").append(schemeName).append(';').append(cost).append("\">Use on Me</a>&nbsp;|&nbsp;");
				htmlBuilder.append("<a action=\"bypass -h npc_%objectId%_givebuffs;").append(schemeName).append(';').append(cost).append(";pet\">Use on Pet</a>&nbsp;|&nbsp;");
				htmlBuilder.append("<a action=\"bypass -h npc_%objectId%_editschemes;Buffs;").append(schemeName).append(";1\">Edit</a>&nbsp;|&nbsp;");
				htmlBuilder.append("<a action=\"bypass -h npc_%objectId%_deletescheme;").append(schemeName).append("\">Delete</a><br>");
			}
		}
		
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		html.setFile(player, getHtmlPath(getId(), 1));
		html.replace("%schemes%", htmlBuilder.toString());
		html.replace("%max_schemes%", SchemeBufferConfig.BUFFER_MAX_SCHEMES);
		html.replace("%objectId%", objectId);
		player.sendPacket(html);
	}
	
	/**
	 * Opens the editing window for a specific player scheme.<br>
	 * It sends an {@code NpcHtmlMessage} to the {@code Player}.<br>
	 * The message contains the skill list and count based on the provided parameters.
	 * @param player The {@code Player} who will view the window.
	 * @param groupType The type of skills to display in the group.
	 * @param schemeName The name of the specific scheme to edit.
	 * @param page The current page number for the skill list.
	 */
	private void showEditSchemeWindow(Player player, String groupType, String schemeName, int page)
	{
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		final List<Integer> schemeSkills = SchemeBufferTable.getInstance().getScheme(player.getObjectId(), schemeName);
		
		html.setFile(player, getHtmlPath(getId(), 2));
		html.replace("%schemename%", schemeName);
		html.replace("%count%", getCountOf(schemeSkills, false) + " / " + player.getStat().getMaxBuffCount() + " buffs, " + getCountOf(schemeSkills, true) + " / " + PlayerConfig.DANCES_MAX_AMOUNT + " dances/songs");
		html.replace("%typesframe%", getTypesFrame(groupType, schemeName));
		html.replace("%skilllistframe%", getGroupSkillList(player, groupType, schemeName, page));
		html.replace("%objectId%", objectId);
		player.sendPacket(html);
	}
	
	/**
	 * Displays the manual buff casting window for a specific category.<br>
	 * It handles pagination and filters skills based on the target type.<br>
	 * The method constructs an HTML message containing the skill list and buttons.
	 * @param player The {@code Player} who will view the window.
	 * @param category The name of the skill category to display.
	 * @param pageValue The page number to show in the list.
	 * @param targetType The type of target for the buffs, such as "me" or "pet".
	 */
	private void showManualWindow(Player player, String category, int pageValue, String targetType)
	{
		final SchemeBufferTable schemeBufferTable = SchemeBufferTable.getInstance();
		final SkillData skillData = SkillData.getInstance();
		
		List<Integer> skillIds = schemeBufferTable.getSkillsIdsByType(category);
		if (skillIds.isEmpty())
		{
			player.sendMessage("That category doesn't contain any skills.");
			return;
		}
		
		final int maxPage = HtmlUtil.countPageNumber(skillIds.size(), PAGE_LIMIT);
		int page = pageValue;
		if (page > maxPage)
		{
			page = maxPage;
		}
		if (page < 1)
		{
			page = 1;
		}
		
		skillIds = skillIds.subList((page - 1) * PAGE_LIMIT, Math.min(page * PAGE_LIMIT, skillIds.size()));
		
		final int objectId = getObjectId();
		final StringBuilder htmlBuilder = new StringBuilder(skillIds.size() * 200);
		
		// Tabs (Me / Pet) - fixed width to avoid clipping.
		htmlBuilder.append("<table width=\"").append(UI_WIDTH).append("\"><tr>");
		
		htmlBuilder.append("<td width=\"").append(UI_HALF_WIDTH).append("\" align=\"center\">");
		if ("me".equalsIgnoreCase(targetType))
		{
			htmlBuilder.append("<font color=\"LEVEL\">Me</font>");
		}
		else
		{
			htmlBuilder.append("<a action=\"bypass -h npc_").append(objectId).append("_manual;").append(category).append(';').append(page).append(";me\">Me</a>");
		}
		htmlBuilder.append("</td>");
		
		htmlBuilder.append("<td width=\"").append(UI_HALF_WIDTH).append("\" align=\"center\">");
		if ("pet".equalsIgnoreCase(targetType))
		{
			htmlBuilder.append("<font color=\"LEVEL\">Pet</font>");
		}
		else
		{
			htmlBuilder.append("<a action=\"bypass -h npc_").append(objectId).append("_manual;").append(category).append(';').append(page).append(";pet\">Pet</a>");
		}
		htmlBuilder.append("</td>");
		
		htmlBuilder.append("</tr></table><br1>");
		
		int row = 0;
		for (int skillId : skillIds)
		{
			final BuffSkillHolder holder = schemeBufferTable.getAvailableBuff(category, skillId);
			if (holder == null)
			{
				continue;
			}
			
			final Skill skill = skillData.getSkill(skillId, holder.getLevel());
			if (skill == null)
			{
				continue;
			}
			
			htmlBuilder.append(((row % 2) == 0) ? "<table width=\"" + UI_WIDTH + "\" bgcolor=\"000000\"><tr>" : "<table width=\"" + UI_WIDTH + "\"><tr>");
			htmlBuilder.append("<td height=40 width=").append(ICON_COL_WIDTH).append(" align=center><img src=\"").append(skill.getIcon()).append("\" width=32 height=32></td>");
			htmlBuilder.append("<td width=").append(NAME_COL_WIDTH).append('>').append(skill.getName()).append("<br1>");
			htmlBuilder.append("<font color=\"B09878\">").append(holder.getDescription()).append("</font></td>");
			htmlBuilder.append("<td width=").append(BTN_COL_WIDTH).append(" align=center><button action=\"bypass -h npc_").append(objectId).append("_castbuff;").append(skillId).append(';').append(category).append(';').append(page).append(';').append(targetType).append("\" ").append("width=32 height=32 back=\"L2UI_CH3.mapbutton_zoomin2\" fore=\"L2UI_CH3.mapbutton_zoomin1\"></td>");
			htmlBuilder.append("</tr></table>");
			htmlBuilder.append("<img src=\"L2UI.SquareGray\" width=").append(UI_WIDTH).append(" height=1>");
			row++;
		}
		
		// Footer - fixed width (never 100%).
		htmlBuilder.append("<br1><img src=\"L2UI.SquareGray\" width=").append(UI_WIDTH).append(" height=1><table width=\"").append(UI_WIDTH).append("\" bgcolor=000000><tr>");
		
		if (page > 1)
		{
			htmlBuilder.append("<td align=left width=").append(FOOTER_SIDE_WIDTH).append("><a action=\"bypass -h npc_").append(objectId).append("_manual;").append(category).append(';').append(page - 1).append(';').append(targetType).append("\">Previous</a></td>");
		}
		else
		{
			htmlBuilder.append("<td align=left width=").append(FOOTER_SIDE_WIDTH).append(">Previous</td>");
		}
		
		htmlBuilder.append("<td align=center width=").append(PAGE_CENTER_WIDTH).append(">Page ").append(page).append("</td>");
		
		if (page < maxPage)
		{
			htmlBuilder.append("<td align=right width=").append(FOOTER_SIDE_WIDTH).append("><a action=\"bypass -h npc_").append(objectId).append("_manual;").append(category).append(';').append(page + 1).append(';').append(targetType).append("\">Next</a></td>");
		}
		else
		{
			htmlBuilder.append("<td align=right width=").append(FOOTER_SIDE_WIDTH).append(">Next</td>");
		}
		
		htmlBuilder.append("</tr></table><img src=\"L2UI.SquareGray\" width=").append(UI_WIDTH).append(" height=1>");
		htmlBuilder.append("<br1><center><a action=\"bypass -h npc_").append(getObjectId()).append("_menu\">Back</a></center>");
		
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		html.setFile(player, getHtmlPath(getId(), 3));
		html.replace("%category%", category);
		html.replace("%skills%", htmlBuilder.toString());
		html.replace("%objectId%", objectId);
		player.sendPacket(html);
	}
	
	/**
	 * Applies auto-buffs to the specified target type.<br>
	 * It checks if the player has a valid pet for summon targets.<br>
	 * The method identifies skills based on the player's class category.<br>
	 * All available buffs are then applied to the player or their summons.
	 * @param player The {@code Player} receiving the buff effects.
	 * @param targetType The type of target to apply buffs to, such as "pet".
	 */
	private void applyAutoBuff(Player player, String targetType)
	{
		final SchemeBufferTable schemeBufferTable = SchemeBufferTable.getInstance();
		final SkillData skillData = SkillData.getInstance();
		
		final Creature target = "pet".equalsIgnoreCase(targetType) ? player.getSummon() : player;
		if (target == null)
		{
			player.sendMessage("You don't have a pet.");
			showMainMenu(player);
			return;
		}
		
		final String category = player.isMageClass() ? "MAGE_GROUP" : "FIGHTER_GROUP";
		final List<Integer> skillIds = schemeBufferTable.getSkillsIdsByType(category);
		
		if (skillIds.isEmpty())
		{
			player.sendMessage("Auto buff configuration is not available.");
			showMainMenu(player);
			return;
		}
		
		for (int skillId : skillIds)
		{
			final BuffSkillHolder holder = schemeBufferTable.getAvailableBuff(category, skillId);
			if (holder == null)
			{
				continue;
			}
			
			final Skill skill = skillData.getSkill(skillId, holder.getLevel());
			if (skill != null)
			{
				skill.applyEffects(this, target);
			}
		}
		
		player.sendMessage("Auto buff applied successfully!");
		showMainMenu(player);
	}
	
	/**
	 * Generates the HTML content for a list of skills based on the group type and scheme.<br>
	 * It handles pagination and checks if each skill is currently selected in the player's scheme.<br>
	 * The method returns an empty message if no skills are found in the specified group.
	 * @param player The {@code Player} object who is requesting the list.
	 * @param groupType The type of skill group to display.
	 * @param schemeName The name of the specific scheme being edited.
	 * @param pageValue The page number to retrieve from the results.
	 * @return A {@code String} containing the formatted HTML for the skill list.
	 */
	private String getGroupSkillList(Player player, String groupType, String schemeName, int pageValue)
	{
		final SchemeBufferTable schemeBufferTable = SchemeBufferTable.getInstance();
		final SkillData skillData = SkillData.getInstance();
		
		List<Integer> skillIds = schemeBufferTable.getSkillsIdsByType(groupType);
		if (skillIds.isEmpty())
		{
			return "That group doesn't contain any skills.";
		}
		
		final int skillIdSize = skillIds.size();
		final int maxPage = HtmlUtil.countPageNumber(skillIdSize, PAGE_LIMIT);
		int page = pageValue;
		if (page > maxPage)
		{
			page = maxPage;
		}
		if (page < 1)
		{
			page = 1;
		}
		
		skillIds = skillIds.subList((page - 1) * PAGE_LIMIT, Math.min(page * PAGE_LIMIT, skillIdSize));
		
		final int objectId = getObjectId();
		final List<Integer> schemeSkills = schemeBufferTable.getScheme(player.getObjectId(), schemeName);
		final StringBuilder htmlBuilder = new StringBuilder(skillIdSize * 150);
		
		int row = 0;
		for (int skillId : skillIds)
		{
			final BuffSkillHolder holder = schemeBufferTable.getAvailableBuff(groupType, skillId);
			if (holder == null)
			{
				continue;
			}
			
			final Skill skill = skillData.getSkill(skillId, 1);
			if (skill == null)
			{
				continue;
			}
			
			htmlBuilder.append(((row % 2) == 0) ? "<table width=\"" + UI_WIDTH + "\" bgcolor=\"000000\"><tr>" : "<table width=\"" + UI_WIDTH + "\"><tr>");
			htmlBuilder.append("<td height=40 width=").append(ICON_COL_WIDTH).append(" align=center><img src=\"").append(skill.getIcon()).append("\" width=32 height=32></td>");
			htmlBuilder.append("<td width=").append(NAME_COL_WIDTH).append('>').append(skill.getName()).append("<br1><font color=\"B09878\">").append(holder.getDescription()).append("</font></td>");
			
			if (schemeSkills.contains(skillId))
			{
				htmlBuilder.append("<td width=").append(BTN_COL_WIDTH).append(" align=center><button action=\"bypass -h npc_%objectId%_skillunselect;").append(groupType).append(';').append(schemeName).append(';').append(skillId).append(';').append(page).append("\" ").append("width=32 height=32 back=\"L2UI_CH3.mapbutton_zoomout2\" fore=\"L2UI_CH3.mapbutton_zoomin1\"></td>");
			}
			else
			{
				htmlBuilder.append("<td width=").append(BTN_COL_WIDTH).append(" align=center><button action=\"bypass -h npc_%objectId%_skillselect;").append(groupType).append(';').append(schemeName).append(';').append(skillId).append(';').append(page).append("\" ").append("width=32 height=32 back=\"L2UI_CH3.mapbutton_zoomin2\" fore=\"L2UI_CH3.mapbutton_zoomin1\"></td>");
			}
			
			htmlBuilder.append("</tr></table><img src=\"L2UI.SquareGray\" width=").append(UI_WIDTH).append(" height=1>");
			row++;
		}
		
		// Footer - fixed width (never 100%).
		htmlBuilder.append("<br1><img src=\"L2UI.SquareGray\" width=").append(UI_WIDTH).append(" height=1><table width=\"").append(UI_WIDTH).append("\" bgcolor=000000><tr>");
		
		if (page > 1)
		{
			htmlBuilder.append("<td align=left width=").append(FOOTER_SIDE_WIDTH).append("><a action=\"bypass -h npc_").append(objectId).append("_editschemes;").append(groupType).append(';').append(schemeName).append(';').append(page - 1).append("\">Previous</a></td>");
		}
		else
		{
			htmlBuilder.append("<td align=left width=").append(FOOTER_SIDE_WIDTH).append(">Previous</td>");
		}
		
		htmlBuilder.append("<td align=center width=").append(PAGE_CENTER_WIDTH).append(">Page ").append(page).append("</td>");
		
		if (page < maxPage)
		{
			htmlBuilder.append("<td align=right width=").append(FOOTER_SIDE_WIDTH).append("><a action=\"bypass -h npc_").append(objectId).append("_editschemes;").append(groupType).append(';').append(schemeName).append(';').append(page + 1).append("\">Next</a></td>");
		}
		else
		{
			htmlBuilder.append("<td align=right width=").append(FOOTER_SIDE_WIDTH).append(">Next</td>");
		}
		
		htmlBuilder.append("</tr></table><img src=\"L2UI.SquareGray\" width=").append(UI_WIDTH).append(" height=1>");
		return htmlBuilder.toString();
	}
	
	/**
	 * Generates an HTML table of skill types for the scheme editor.<br>
	 * It creates links to different schemes based on the provided group and name.
	 * @param groupType The type of group currently being edited.
	 * @param schemeName The name of the specific scheme being viewed.
	 * @return A {@code String} containing the HTML table markup.
	 */
	private static String getTypesFrame(String groupType, String schemeName)
	{
		final StringBuilder htmlBuilder = new StringBuilder(500);
		htmlBuilder.append("<table>");
		
		int count = 0;
		for (String type : SchemeBufferTable.getInstance().getSkillTypes())
		{
			if (count == 0)
			{
				htmlBuilder.append("<tr>");
			}
			
			if (groupType.equalsIgnoreCase(type))
			{
				htmlBuilder.append("<td width=65>").append(type).append("</td>");
			}
			else
			{
				htmlBuilder.append("<td width=65><a action=\"bypass -h npc_%objectId%_editschemes;").append(type).append(';').append(schemeName).append(";1\">").append(type).append("</a></td>");
			}
			
			count++;
			if (count == TYPES_PER_ROW)
			{
				htmlBuilder.append("</tr>");
				count = 0;
			}
		}
		
		if (count != 0)
		{
			htmlBuilder.append("</tr>");
		}
		
		htmlBuilder.append("</table>");
		return htmlBuilder.toString();
	}
	
	/**
	 * Converts a string into an unsigned integer.<br>
	 * Returns {@code null} if the input is invalid or exceeds the maximum value of an {@code int}.
	 * @param value The string to be parsed.
	 * @return The parsed {@code Integer} value, or {@code null} if parsing fails.
	 */
	private static Integer parseUnsignedInt(String value)
	{
		if ((value == null) || value.isEmpty())
		{
			return null;
		}
		
		int result = 0;
		for (int i = 0; i < value.length(); i++)
		{
			final char c = value.charAt(i);
			if ((c < '0') || (c > '9'))
			{
				return null;
			}
			
			final int digit = c - '0';
			if (result > ((Integer.MAX_VALUE - digit) / 10))
			{
				return null;
			}
			result = (result * 10) + digit;
		}
		return result;
	}
	
	/**
	 * Calculates the total cost for a list of skills.<br>
	 * It checks if a static cost is configured in {@code SchemeBufferConfig}.<br>
	 * If no static cost exists, it sums the prices from {@code SchemeBufferTable}.
	 * @param list The list of skill IDs to calculate the fee for.
	 * @return The total calculated fee as an {@code int}.
	 */
	private static int getFee(List<Integer> list)
	{
		if (SchemeBufferConfig.BUFFER_STATIC_BUFF_COST > 0)
		{
			return list.size() * SchemeBufferConfig.BUFFER_STATIC_BUFF_COST;
		}
		
		int fee = 0;
		for (int skillId : list)
		{
			final BuffSkillHolder holder = SchemeBufferTable.getInstance().getAvailableBuff(skillId);
			if (holder != null)
			{
				fee += holder.getPrice();
			}
		}
		return fee;
	}
	
	/**
	 * Calculates the number of skills that match a specific type.<br>
	 * It checks if each skill in the list is a dance based on the {@code dances} flag.
	 * @param skills The list of skill IDs to check.
	 * @param dances A boolean indicating whether to count dance skills as {@code true} or non-dance skills as {@code false}.
	 * @return The total count of matching skills.
	 */
	private static int getCountOf(List<Integer> skills, boolean dances)
	{
		final SkillData skillData = SkillData.getInstance();
		
		int count = 0;
		for (int skillId : skills)
		{
			final Skill skill = skillData.getSkill(skillId, 1);
			if ((skill != null) && (skill.isDance() == dances))
			{
				count++;
			}
		}
		return count;
	}
}
