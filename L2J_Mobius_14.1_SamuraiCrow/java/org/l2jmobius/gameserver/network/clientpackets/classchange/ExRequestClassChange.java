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
package org.l2jmobius.gameserver.network.clientpackets.classchange;

import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.network.serverpackets.classchange.ExClassChangeSetAlarm;

/**
 * Handles the client request to change a character's class.<br>
 * This packet is used when a player attempts to transition into a new {@code PlayerClass}.
 * @author Mobius
 */
public class ExRequestClassChange extends ClientPacket
{
	private int _classId;
	private static final String AWAKE_POWER_REWARDED_VAR = "AWAKE_POWER_REWARDED";
	
	// Reward
	private static final int CHAOS_POMANDER = 37374;
	private static final int VITALITY_MAINTAINING_RUNE = 80712;
	private static final int AWAKE_POWER_EVIS = 40268;
	private static final int AWAKE_POWER_SAYHA = 40269;
	private static final int AWAKE_POWER_SHINE = 82967;
	private static final int AWAKE_POWER_WARG = 83564;
	private static final int AWAKE_POWER_SAMURAI = 83716;
	private static final int EXALTED_CUTTER = 81157;
	private static final int EXALTED_SLASHER = 81158;
	private static final int EXALTED_AVENGER = 81159;
	private static final int EXALTED_FIGHTER = 81160;
	private static final int EXALTED_STORMER = 81161;
	private static final int EXALTED_THROWER = 81162;
	private static final int EXALTED_GUARDIAN = 81163;
	private static final int EXALTED_BUSTER = 81164;
	private static final int EXALTED_CASTER = 81165;
	private static final int EXALTED_RETRIBUTER = 81166;
	private static final int EXALTED_DUAL_SWORDS = 81167;
	private static final int EXALTED_DUAL_DAGGERS = 81168;
	private static final Map<CategoryType, Integer> AWAKE_POWER = new EnumMap<>(CategoryType.class);
	static
	{
		AWAKE_POWER.put(CategoryType.WARG_ALL_CLASS, 83564);
		AWAKE_POWER.put(CategoryType.SHINE_MAKER_ALL_CLASS, 82967);
		AWAKE_POWER.put(CategoryType.SIXTH_SIGEL_GROUP, 32264);
		AWAKE_POWER.put(CategoryType.SIXTH_TIR_GROUP, 32265);
		AWAKE_POWER.put(CategoryType.SIXTH_OTHEL_GROUP, 32266);
		AWAKE_POWER.put(CategoryType.SIXTH_YR_GROUP, 32267);
		AWAKE_POWER.put(CategoryType.SIXTH_FEOH_GROUP, 32268);
		AWAKE_POWER.put(CategoryType.SIXTH_WYNN_GROUP, 32269);
		AWAKE_POWER.put(CategoryType.SIXTH_IS_GROUP, 32270);
		AWAKE_POWER.put(CategoryType.SIXTH_EOLH_GROUP, 32271);
	}
	
	@Override
	protected void readImpl()
	{
		_classId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		// Check if class id is valid.
		boolean canChange = false;
		for (PlayerClass cId : player.getPlayerClass().getNextClasses())
		{
			if (cId.getId() == _classId)
			{
				canChange = true;
				break;
			}
		}
		
		if (!canChange //
			&& (_classId != PlayerClass.FEOH_SOUL_HOUND.getId()) && (player.getPlayerClass() != PlayerClass.FEMALE_SOUL_HOUND)) // Female Soul Hound fix.
		{
			PacketLogger.warning(player + " tried to change class from " + player.getPlayerClass() + " to " + PlayerClass.getPlayerClass(_classId) + "!");
			return;
		}
		
		// Check for player proper class group and level.
		canChange = false;
		final int playerLevel = player.getLevel();
		if (player.isInCategory(CategoryType.FIRST_CLASS_GROUP) && (playerLevel >= 18))
		{
			canChange = CategoryData.getInstance().isInCategory(player.getRace() == Race.ERTHEIA ? CategoryType.THIRD_CLASS_GROUP : CategoryType.SECOND_CLASS_GROUP, _classId);
		}
		else if (player.isInCategory(CategoryType.SECOND_CLASS_GROUP) && (playerLevel >= 38))
		{
			canChange = CategoryData.getInstance().isInCategory(CategoryType.THIRD_CLASS_GROUP, _classId);
		}
		else if (player.isInCategory(CategoryType.THIRD_CLASS_GROUP) && (playerLevel >= 76))
		{
			canChange = CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, _classId);
		}
		else if (player.isInCategory(CategoryType.FOURTH_CLASS_GROUP) && (playerLevel >= 85))
		{
			canChange = CategoryData.getInstance().isInCategory(CategoryType.SIXTH_CLASS_GROUP, _classId);
		}
		
		// Change class.
		if (canChange)
		{
			player.setPlayerClass(_classId);
			if (player.isSubClassActive())
			{
				player.getSubClasses().get(player.getClassIndex()).setPlayerClass(player.getActiveClass());
			}
			else
			{
				player.setBaseClass(player.getActiveClass());
			}
			
			if (player.isInCategory(CategoryType.SIXTH_CLASS_GROUP))
			{
				SkillTreeData.getInstance().cleanSkillUponChangeClass(player); // TODO: Move to skill learn method?
				for (SkillLearn skill : SkillTreeData.getInstance().getRaceSkillTree(player.getRace()))
				{
					player.addSkill(SkillData.getInstance().getSkill(skill.getSkillId(), skill.getSkillLevel()), true);
				}
				
				if (!PlayerConfig.DISABLE_TUTORIAL && !player.getVariables().getBoolean(AWAKE_POWER_REWARDED_VAR, false))
				{
					player.addItem(ItemProcessType.REWARD, VITALITY_MAINTAINING_RUNE, 1, player, true);
					player.addItem(ItemProcessType.REWARD, CHAOS_POMANDER, 2, player, true);
					giveExaltedWeapon(player);
					if (player.isInCategory(CategoryType.SAMURAI_ALL_CLASS))
					{
						player.getVariables().set(AWAKE_POWER_REWARDED_VAR, true);
						player.addItem(ItemProcessType.REWARD, AWAKE_POWER_SAMURAI, 1, player, true);
					}
					else if (player.isInCategory(CategoryType.WARG_ALL_CLASS))
					{
						player.getVariables().set(AWAKE_POWER_REWARDED_VAR, true);
						player.addItem(ItemProcessType.REWARD, AWAKE_POWER_WARG, 1, player, true);
					}
					else if (player.isInCategory(CategoryType.SHINE_MAKER_ALL_CLASS))
					{
						player.getVariables().set(AWAKE_POWER_REWARDED_VAR, true);
						player.addItem(ItemProcessType.REWARD, AWAKE_POWER_SHINE, 1, player, true);
					}
					else if (player.getRace() == Race.ERTHEIA)
					{
						if (player.getPlayerClass() == PlayerClass.EVISCERATOR)
						{
							player.getVariables().set(AWAKE_POWER_REWARDED_VAR, true);
							player.addItem(ItemProcessType.REWARD, AWAKE_POWER_EVIS, 1, player, true);
						}
						
						if (player.getPlayerClass() == PlayerClass.SAYHA_SEER)
						{
							player.getVariables().set(AWAKE_POWER_REWARDED_VAR, true);
							player.addItem(ItemProcessType.REWARD, AWAKE_POWER_SAYHA, 1, player, true);
						}
					}
					else
					{
						for (Entry<CategoryType, Integer> ent : AWAKE_POWER.entrySet())
						{
							if (player.isInCategory(ent.getKey()))
							{
								player.getVariables().set(AWAKE_POWER_REWARDED_VAR, true);
								player.addItem(ItemProcessType.REWARD, ent.getValue().intValue(), 1, player, true);
								break;
							}
						}
					}
				}
			}
			
			if (PlayerConfig.AUTO_LEARN_SKILLS)
			{
				player.giveAvailableSkills(PlayerConfig.AUTO_LEARN_FS_SKILLS, PlayerConfig.AUTO_LEARN_FP_SKILLS, true, PlayerConfig.AUTO_LEARN_SKILLS_WITHOUT_ITEMS);
			}
			
			player.store(false); // Save player cause if server crashes before this char is saved, he will lose class.
			player.broadcastUserInfo();
			player.sendSkillList();
			player.sendPacket(new PlaySound("ItemSound.quest_fanfare_2"));
			
			if (PlayerConfig.DISABLE_TUTORIAL && !player.isInCategory(CategoryType.SIXTH_CLASS_GROUP) //
				&& ((player.isInCategory(CategoryType.SECOND_CLASS_GROUP) && (playerLevel >= 38)) //
					|| (player.isInCategory(CategoryType.THIRD_CLASS_GROUP) && (playerLevel >= 76)) //
					|| (player.isInCategory(CategoryType.FOURTH_CLASS_GROUP) && (playerLevel >= 85))))
			{
				player.sendPacket(ExClassChangeSetAlarm.STATIC_PACKET);
			}
		}
	}
	
	/**
	 * Gives the Exalted weapon of the awakened class.
	 * @param player The awakened player.
	 */
	private void giveExaltedWeapon(Player player)
	{
		switch (player.getPlayerClass())
		{
			case SIGEL_PHOENIX_KNIGHT:
			case SIGEL_HELL_KNIGHT:
			case SIGEL_EVA_TEMPLAR:
			case SIGEL_SHILLIEN_TEMPLAR:
			case SIGEL_DEATH_KNIGHT:
			case ISS_SWORD_MUSE:
			case ISS_DOMINATOR:
			case SAMURAI:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_CUTTER, 1, player, true);
				break;
			}
			case TYRR_TITAN:
			case TYRR_DOOMBRINGER:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_SLASHER, 1, player, true);
				break;
			}
			case TYRR_MAESTRO:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_AVENGER, 1, player, true);
				break;
			}
			case TYRR_GRAND_KHAVATARI:
			case EVISCERATOR:
			case WARG_4:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_FIGHTER, 1, player, true);
				break;
			}
			case TYRR_DREADNOUGHT:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_STORMER, 1, player, true);
				break;
			}
			case YUL_SAGITTARIUS:
			case YUL_MOONLIGHT_SENTINEL:
			case YUL_GHOST_SENTINEL:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_THROWER, 1, player, true);
				break;
			}
			case YUL_TRICKSTER:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_GUARDIAN, 1, player, true);
				break;
			}
			case FEOH_ARCHMAGE:
			case FEOH_SOULTAKER:
			case FEOH_MYSTIC_MUSE:
			case FEOH_STORM_SCREAMER:
			case FEOH_SOUL_HOUND:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_BUSTER, 1, player, true);
				break;
			}
			case AEORE_CARDINAL:
			case AEORE_EVA_SAINT:
			case AEORE_SHILLIEN_SAINT:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_CASTER, 1, player, true);
				break;
			}
			case WYNN_ARCANA_LORD:
			case WYNN_ELEMENTAL_MASTER:
			case WYNN_SPECTRAL_MASTER:
			case SAYHA_SEER:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_RETRIBUTER, 1, player, true);
				break;
			}
			case TYRR_DUELIST:
			case ISS_HIEROPHANT:
			case ISS_SPECTRAL_DANCER:
			case ISS_DOOMCRYER:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_DUAL_SWORDS, 1, player, true);
				break;
			}
			case OTHELL_ADVENTURER:
			case OTHELL_WIND_RIDER:
			case OTHELL_GHOST_HUNTER:
			case OTHELL_FORTUNE_SEEKER:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_DUAL_DAGGERS, 1, player, true);
				break;
			}
			case SHINE_MAKER:
			{
				player.addItem(ItemProcessType.REWARD, EXALTED_SLASHER, 1, player, true);
				player.addItem(ItemProcessType.REWARD, EXALTED_THROWER, 1, player, true);
				break;
			}
		}
	}
}
