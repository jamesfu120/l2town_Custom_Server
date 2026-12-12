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

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.data.xml.MultisellData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.ExHeroList;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Manages the behavior and logic for {@code Olympiad} NPC instances.<br>
 * This class handles specific interactions related to olympiad events within the game world.
 * @author godson, Mobius
 */
public class OlympiadManager extends Npc
{
	private static Logger _logOlymp = Logger.getLogger(OlympiadManager.class.getName());
	
	private static final int GATE_PASS = OlympiadConfig.OLYMPIAD_COMP_RITEM;
	private static final String FEWER_THAN = "Fewer than " + String.valueOf(OlympiadConfig.OLYMPIAD_REG_DISPLAY);
	private static final String MORE_THAN = "More than " + String.valueOf(OlympiadConfig.OLYMPIAD_REG_DISPLAY);
	private static final SkillHolder[] ALLOWED_BUFFS =
	{
		new SkillHolder(4357, 2), // Haste Lv2
		new SkillHolder(4342, 2), // Wind Walk Lv2
		new SkillHolder(4356, 3), // Empower Lv3
		new SkillHolder(4355, 3), // Acumen Lv3
		new SkillHolder(4351, 6), // Concentration Lv6
		new SkillHolder(4345, 3), // Might Lv3
		new SkillHolder(4358, 3), // Guidance Lv3
		new SkillHolder(4359, 3), // Focus Lv3
		new SkillHolder(4360, 3), // Death Whisper Lv3
		new SkillHolder(4352, 2), // Berserker Spirit Lv2
	};
	
	/**
	 * Creates a new instance of {@code OlympiadManager}.<br>
	 * This constructor initializes the NPC using the provided template.<br>
	 * It also sets the specific instance type to {@code InstanceType.OlympiadManager}.
	 * @param template The {@code NpcTemplate} used to create this manager.
	 */
	public OlympiadManager(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.OlympiadManager);
	}
	
	/**
	 * Handles bypass feedback commands from a {@code Player}.<br>
	 * It processes specific strings to show chat windows or send HTML packets.<br>
	 * If the command does not match known patterns, it calls the superclass method.
	 * @param player The {@code Player} who sent the command.
	 * @param command The string command received from the client.
	 */
	@Override
	public void onBypassFeedback(Player player, String command)
	{
		if (command.startsWith("OlympiadDesc"))
		{
			final int val = Integer.parseInt(command.substring(13, 14));
			final String suffix = command.substring(14);
			showChatWindow(player, val, suffix);
		}
		else if (command.startsWith("OlympiadNoble"))
		{
			if (player.getClassIndex() != 0)
			{
				final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
				html.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "noble_desc5.htm");
				html.replace("%objectId%", String.valueOf(getObjectId()));
				player.sendPacket(html);
				return;
			}
			
			if (!player.isNoble() || (player.getPlayerClass().level() < 3))
			{
				final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
				html.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "noble_desc6.htm");
				html.replace("%objectId%", String.valueOf(getObjectId()));
				player.sendPacket(html);
				return;
			}
			
			final int val = Integer.parseInt(command.substring(14));
			final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
			
			switch (val)
			{
				case 1:
				{
					Olympiad.getInstance().unRegisterNoble(player);
					break;
				}
				case 2:
				{
					int classed = 0;
					int nonClassed = 0;
					final int[] array = Olympiad.getInstance().getWaitingList();
					if (array != null)
					{
						classed = array[0];
						nonClassed = array[1];
					}
					
					html.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "noble_registered.htm");
					if (OlympiadConfig.OLYMPIAD_REG_DISPLAY > 0)
					{
						html.replace("%listClassed%", classed < OlympiadConfig.OLYMPIAD_REG_DISPLAY ? FEWER_THAN : MORE_THAN);
						html.replace("%listNonClassedTeam%", FEWER_THAN);
						html.replace("%listNonClassed%", nonClassed < OlympiadConfig.OLYMPIAD_REG_DISPLAY ? FEWER_THAN : MORE_THAN);
					}
					else
					{
						html.replace("%listClassed%", String.valueOf(classed));
						html.replace("%listNonClassedTeam%", "0");
						html.replace("%listNonClassed%", String.valueOf(nonClassed));
					}
					
					html.replace("%objectId%", String.valueOf(getObjectId()));
					player.sendPacket(html);
					break;
				}
				case 3:
				{
					final int points = Olympiad.getInstance().getNoblePoints(player.getObjectId());
					html.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "noble_points1.htm");
					html.replace("%points%", String.valueOf(points));
					html.replace("%objectId%", String.valueOf(getObjectId()));
					player.sendPacket(html);
					break;
				}
				case 4:
				{
					Olympiad.getInstance().registerNoble(player, false);
					break;
				}
				case 5:
				{
					Olympiad.getInstance().registerNoble(player, true);
					break;
				}
				case 6:
				{
					if (player.getVariables().getInt(Olympiad.UNCLAIMED_OLYMPIAD_PASSES_VAR, 0) > 0)
					{
						html.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "noble_settle.htm");
						html.replace("%objectId%", String.valueOf(getObjectId()));
						player.sendPacket(html);
					}
					else
					{
						html.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "noble_nopoints.htm");
						html.replace("%objectId%", String.valueOf(getObjectId()));
						player.sendPacket(html);
					}
					break;
				}
				case 7:
				{
					MultisellData.getInstance().separateAndSend(102, player, this, false);
					break;
				}
				case 8:
				{
					MultisellData.getInstance().separateAndSend(103, player, this, false);
					break;
				}
				case 9:
				{
					final int point = Olympiad.getInstance().getLastNobleOlympiadPoints(player.getObjectId());
					html.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "noble_points2.htm");
					html.replace("%points%", String.valueOf(point));
					html.replace("%objectId%", String.valueOf(getObjectId()));
					player.sendPacket(html);
					break;
				}
				case 10:
				{
					final int passes = player.getVariables().getInt(Olympiad.UNCLAIMED_OLYMPIAD_PASSES_VAR, 0);
					if (passes > 0)
					{
						player.getVariables().remove(Olympiad.UNCLAIMED_OLYMPIAD_PASSES_VAR);
						player.addItem(ItemProcessType.REWARD, GATE_PASS, passes * OlympiadConfig.OLYMPIAD_GP_PER_POINT, player, true);
					}
					break;
				}
				default:
				{
					_logOlymp.warning("Olympiad System: Could not send packet for request " + val);
					break;
				}
			}
		}
		else if (command.startsWith("OlyBuff"))
		{
			final String[] params = command.split(" ");
			if (!StringUtil.isNumeric(params[1]))
			{
				LOGGER.warning("Olympiad Buffer Warning: npcId = " + this + " has invalid buffGroup set in the bypass for the buff selected: " + params[1]);
				return;
			}
			
			final int index = Integer.parseInt(params[1]);
			if ((index < 0) || (index >= ALLOWED_BUFFS.length))
			{
				LOGGER.warning("Olympiad Buffer Warning: npcId = " + this + " has invalid index sent in the bypass: " + index);
				return;
			}
			
			final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
			
			setTarget(player);
			
			if (player.getOlympiadBuffCount() > 0)
			{
				final Skill skill = ALLOWED_BUFFS[index].getSkill();
				if (skill != null)
				{
					int buffCount = player.getOlympiadBuffCount();
					broadcastPacket(new MagicSkillUse(this, player, skill.getId(), skill.getLevel(), 0, 0));
					skill.applyEffects(player, player);
					player.setOlympiadBuffCount(--buffCount);
				}
			}
			
			if (player.getOlympiadBuffCount() > 0)
			{
				html.setFile(player, player.getOlympiadBuffCount() == 5 ? Olympiad.OLYMPIAD_HTML_PATH + "olympiad_buffs.htm" : Olympiad.OLYMPIAD_HTML_PATH + "olympiad_5buffs.htm");
				html.replace("%objectId%", String.valueOf(getObjectId()));
				player.sendPacket(html);
			}
			else
			{
				html.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "olympiad_nobuffs.htm");
				html.replace("%objectId%", String.valueOf(getObjectId()));
				player.sendPacket(html);
				deleteMe();
			}
		}
		else if (command.startsWith("Olympiad"))
		{
			final int val = Integer.parseInt(command.substring(9, 10));
			final NpcHtmlMessage reply = new NpcHtmlMessage(getObjectId());
			
			switch (val)
			{
				case 1:
				{
					final Map<Integer, String> matches = Olympiad.getInstance().getMatchList();
					reply.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "olympiad_observe1.htm");
					for (int i = 0; i < Olympiad.getStadiumCount(); i++)
					{
						final int arenaID = i + 1;
						
						// &$906; -> \\&\\$906;
						reply.replace("%title" + arenaID + "%", matches.getOrDefault(i, "\\&$906;"));
					}
					
					reply.replace("%objectId%", String.valueOf(getObjectId()));
					player.sendPacket(reply);
					break;
				}
				case 2:
				{
					// for example >> Olympiad 1_88
					final int classId = Integer.parseInt(command.substring(11));
					if (((classId >= 88) && (classId <= 118)) || ((classId >= 131) && (classId <= 134)) || (classId == 136))
					{
						final List<String> names = Olympiad.getInstance().getClassLeaderBoard(classId);
						reply.setFile(player, Olympiad.OLYMPIAD_HTML_PATH + "olympiad_ranking.htm");
						int index = 1;
						for (String name : names)
						{
							reply.replace("%place" + index + "%", String.valueOf(index));
							reply.replace("%rank" + index + "%", name);
							index++;
							if (index > 15)
							{
								break;
							}
						}
						
						for (; index <= 15; index++)
						{
							reply.replace("%place" + index + "%", "");
							reply.replace("%rank" + index + "%", "");
						}
						
						reply.replace("%objectId%", String.valueOf(getObjectId()));
						player.sendPacket(reply);
					}
					break;
				}
				case 3:
				{
					final int id = Integer.parseInt(command.substring(11));
					Olympiad.addSpectator(id, player, true);
					break;
				}
				case 4:
				{
					player.sendPacket(new ExHeroList());
					break;
				}
				default:
				{
					_logOlymp.warning("Olympiad System: Could not send packet for request " + val);
					break;
				}
			}
		}
		else
		{
			super.onBypassFeedback(player, command);
		}
	}
	
	/**
	 * Displays a specific chat window to a player.<br>
	 * This method determines the correct HTML file based on the provided value and suffix.
	 * @param player The {@code Player} who will see the window.
	 * @param value An integer used to identify the specific description or content.
	 * @param suffix A string appended to the filename, which can be {@code null}.
	 */
	public void showChatWindow(Player player, int value, String suffix)
	{
		String filename = Olympiad.OLYMPIAD_HTML_PATH;
		filename += "noble_desc" + value;
		filename += (suffix != null) ? suffix + ".htm" : ".htm";
		if (filename.equals(Olympiad.OLYMPIAD_HTML_PATH + "noble_desc0.htm"))
		{
			filename = Olympiad.OLYMPIAD_HTML_PATH + "noble_main.htm";
		}
		
		showChatWindow(player, filename);
	}
}
