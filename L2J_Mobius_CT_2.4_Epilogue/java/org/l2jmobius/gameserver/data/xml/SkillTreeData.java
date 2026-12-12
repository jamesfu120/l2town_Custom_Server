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
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.enums.player.SocialClass;
import org.l2jmobius.gameserver.entity.actor.holders.player.SubClassHolder;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.skill.CommonSkill;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.AcquireSkillType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn.SubClassData;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class loads and manages the skill trees for characters and pledges from XML data.<br>
 * It handles various categories including class-specific, common, and clan-related skills.<br>
 * The {@code SkillTreeData} class allows for custom progression paths by defining parent IDs within the configuration.
 * @author Zoey76, Mobius
 */
public class SkillTreeData implements IXmlReader
{
	// ClassId, Map of Skill Hash Code, SkillLearn
	private final Map<PlayerClass, Map<Integer, SkillLearn>> _classSkillTrees = new ConcurrentHashMap<>();
	private final Map<PlayerClass, Map<Integer, SkillLearn>> _completeClassSkillTree = new HashMap<>();
	private final Map<PlayerClass, Map<Integer, SkillLearn>> _transferSkillTrees = new ConcurrentHashMap<>();
	
	// Skill Hash Code, SkillLearn
	private final Map<Integer, SkillLearn> _collectSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _fishingSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _pledgeSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _subClassSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _subPledgeSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _transformSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _commonSkillTree = new ConcurrentHashMap<>();
	
	// Other skill trees
	private final Map<Integer, SkillLearn> _nobleSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _heroSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _gameMasterSkillTree = new ConcurrentHashMap<>();
	private final Map<Integer, SkillLearn> _gameMasterAuraSkillTree = new ConcurrentHashMap<>();
	
	// Checker, sorted arrays of hash codes
	private Map<Integer, int[]> _skillsByClassIdHashCodes; // Occupation skills
	private Map<Integer, int[]> _skillsByRaceHashCodes; // Race-specific Transformations
	private int[] _allSkillsHashCodes; // Fishing, Collection, Transformations, Common Skills.
	
	/** Parent class Ids are read from XML and stored in this map, to allow easy customization. */
	private final Map<PlayerClass, PlayerClass> _parentClassMap = new LinkedHashMap<>();
	
	private boolean _loading = true;
	
	/**
	 * Calculates the hash code for a skill based on its id and level.
	 * @param skillId The unique identifier of the skill.
	 * @param skillLevel The current level of the skill.
	 * @return The combined hash code as an {@code int}.
	 */
	private static int getSkillHashCode(int skillId, int skillLevel)
	{
		return (skillId * 1021) + skillLevel;
	}
	
	/**
	 * Initializes a new instance of the {@code SkillTreeData} class.<br>
	 * This constructor automatically calls the {@code load()} method to populate data.
	 */
	protected SkillTreeData()
	{
		load();
	}
	
	/**
	 * Loads the skill tree data from the configuration files.<br>
	 * This method clears all existing caches and parses the datapack directory.<br>
	 * It also generates the complete class skill trees and check arrays.
	 */
	@Override
	public void load()
	{
		_loading = true;
		_parentClassMap.clear();
		_classSkillTrees.clear();
		_collectSkillTree.clear();
		_fishingSkillTree.clear();
		_pledgeSkillTree.clear();
		_subClassSkillTree.clear();
		_subPledgeSkillTree.clear();
		_transferSkillTrees.clear();
		_transformSkillTree.clear();
		_nobleSkillTree.clear();
		_heroSkillTree.clear();
		_gameMasterSkillTree.clear();
		_gameMasterAuraSkillTree.clear();
		
		// Load files.
		parseDatapackDirectory("data/stats/players/skillTrees/", true);
		
		// Cache the complete class skill trees.
		_completeClassSkillTree.clear();
		for (Entry<PlayerClass, Map<Integer, SkillLearn>> entry : _classSkillTrees.entrySet())
		{
			final Map<Integer, SkillLearn> skillTree = new LinkedHashMap<>();
			
			// Add all skills that belong to all classes.
			skillTree.putAll(_commonSkillTree);
			
			final PlayerClass entryPlayerClass = entry.getKey();
			PlayerClass currentPlayerClass = entryPlayerClass;
			
			final List<PlayerClass> classSequence = new ArrayList<>();
			while (currentPlayerClass != null)
			{
				classSequence.addFirst(currentPlayerClass);
				currentPlayerClass = _parentClassMap.get(currentPlayerClass);
			}
			
			for (PlayerClass cid : classSequence)
			{
				final Map<Integer, SkillLearn> classSkillTree = _classSkillTrees.get(cid);
				if (classSkillTree != null)
				{
					skillTree.putAll(classSkillTree);
				}
			}
			
			_completeClassSkillTree.put(entryPlayerClass, skillTree);
		}
		
		// Generate check arrays.
		generateCheckArrays();
		
		// Logs a report with skill trees info.
		report();
		
		_loading = false;
	}
	
	/**
	 * Parses the skill tree data from an XML document.<br>
	 * This method reads the {@code Document} and populates various internal skill maps.<br>
	 * It identifies different types of trees such as class, race, and transfer skills.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		int cId = -1;
		PlayerClass playerClass = null;
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("skillTree".equalsIgnoreCase(d.getNodeName()))
					{
						final Map<Integer, SkillLearn> classSkillTree = new HashMap<>();
						final Map<Integer, SkillLearn> trasferSkillTree = new HashMap<>();
						final String type = d.getAttributes().getNamedItem("type").getNodeValue();
						Node attr = d.getAttributes().getNamedItem("classId");
						if (attr != null)
						{
							cId = Integer.parseInt(attr.getNodeValue());
							playerClass = PlayerClass.getPlayerClass(cId);
						}
						else
						{
							cId = -1;
						}
						
						attr = d.getAttributes().getNamedItem("parentClassId");
						if (attr != null)
						{
							final int parentClassId = Integer.parseInt(attr.getNodeValue());
							if ((cId > -1) && (cId != parentClassId) && (parentClassId > -1) && !_parentClassMap.containsKey(playerClass))
							{
								_parentClassMap.put(playerClass, PlayerClass.getPlayerClass(parentClassId));
							}
						}
						
						for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling())
						{
							if ("skill".equalsIgnoreCase(c.getNodeName()))
							{
								final StatSet learnSkillSet = new StatSet();
								NamedNodeMap attrs = c.getAttributes();
								for (int i = 0; i < attrs.getLength(); i++)
								{
									attr = attrs.item(i);
									learnSkillSet.set(attr.getNodeName(), attr.getNodeValue());
								}
								
								final SkillLearn skillLearn = new SkillLearn(learnSkillSet);
								for (Node b = c.getFirstChild(); b != null; b = b.getNextSibling())
								{
									attrs = b.getAttributes();
									switch (b.getNodeName())
									{
										case "item":
										{
											skillLearn.addRequiredItem(new ItemHolder(parseInteger(attrs, "id"), parseInteger(attrs, "count")));
											break;
										}
										case "preRequisiteSkill":
										{
											skillLearn.addPreReqSkill(new SkillHolder(parseInteger(attrs, "id"), parseInteger(attrs, "lvl")));
											break;
										}
										case "race":
										{
											skillLearn.addRace(Race.valueOf(b.getTextContent()));
											break;
										}
										case "residenceId":
										{
											skillLearn.addResidenceId(Integer.parseInt(b.getTextContent()));
											break;
										}
										case "socialClass":
										{
											skillLearn.setSocialClass(Enum.valueOf(SocialClass.class, b.getTextContent()));
											break;
										}
										case "subClassConditions":
										{
											skillLearn.addSubclassConditions(parseInteger(attrs, "slot"), parseInteger(attrs, "lvl"));
											break;
										}
									}
								}
								
								final int skillHashCode = getSkillHashCode(skillLearn.getSkillId(), skillLearn.getSkillLevel());
								switch (type)
								{
									case "classSkillTree":
									{
										if (cId != -1)
										{
											classSkillTree.put(skillHashCode, skillLearn);
										}
										else
										{
											_commonSkillTree.put(skillHashCode, skillLearn);
										}
										break;
									}
									case "transferSkillTree":
									{
										trasferSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "collectSkillTree":
									{
										_collectSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "fishingSkillTree":
									{
										_fishingSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "pledgeSkillTree":
									{
										_pledgeSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "subClassSkillTree":
									{
										_subClassSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "subPledgeSkillTree":
									{
										_subPledgeSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "transformSkillTree":
									{
										_transformSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "nobleSkillTree":
									{
										_nobleSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "heroSkillTree":
									{
										_heroSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "gameMasterSkillTree":
									{
										_gameMasterSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									case "gameMasterAuraSkillTree":
									{
										_gameMasterAuraSkillTree.put(skillHashCode, skillLearn);
										break;
									}
									default:
									{
										LOGGER.warning(getClass().getSimpleName() + ": Unknown Skill Tree type: " + type + "!");
									}
								}
							}
						}
						
						if (type.equals("transferSkillTree"))
						{
							_transferSkillTrees.put(playerClass, trasferSkillTree);
						}
						else if (type.equals("classSkillTree") && (cId > -1))
						{
							if (!_classSkillTrees.containsKey(playerClass))
							{
								_classSkillTrees.put(playerClass, classSkillTree);
							}
							else
							{
								_classSkillTrees.get(playerClass).putAll(classSkillTree);
							}
						}
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves the full skill tree for a specific player class.<br>
	 * This method returns all skills associated with the provided {@code PlayerClass}.<br>
	 * If no data exists for the class, it returns an empty map.
	 * @param playerClass The {@code PlayerClass} to look up.
	 * @return A {@code Map} containing the skill IDs and their corresponding {@code SkillLearn} objects.
	 */
	public Map<Integer, SkillLearn> getCompleteClassSkillTree(PlayerClass playerClass)
	{
		return _completeClassSkillTree.getOrDefault(playerClass, Collections.emptyMap());
	}
	
	/**
	 * Retrieves the skill tree for a specific player class.<br>
	 * If the class level is 3 or higher, it returns the parent class tree.<br>
	 * Otherwise, it returns the tree mapped to the current class.
	 * @param playerClass The {@code PlayerClass} to retrieve the tree for.
	 * @return A {@code Map} containing the skill IDs and their corresponding {@code SkillLearn} data.
	 */
	public Map<Integer, SkillLearn> getTransferSkillTree(PlayerClass playerClass)
	{
		if (playerClass.level() >= 3)
		{
			return getTransferSkillTree(playerClass.getParent());
		}
		
		return _transferSkillTrees.get(playerClass);
	}
	
	/**
	 * Retrieves the common skill tree data.<br>
	 * This map contains skills that are shared across different classes.
	 * @return a {@code Map} where the key is an {@code Integer} and the value is a {@code SkillLearn} object.
	 */
	public Map<Integer, SkillLearn> getCommonSkillTree()
	{
		return _commonSkillTree;
	}
	
	/**
	 * Retrieves the collection skill tree data.<br>
	 * This method returns a map of all skills associated with collecting.
	 * @return A {@code Map} where the key is an {@code Integer} and the value is a {@code SkillLearn} object.
	 */
	public Map<Integer, SkillLearn> getCollectSkillTree()
	{
		return _collectSkillTree;
	}
	
	/**
	 * Retrieves the skill tree for fishing.<br>
	 * This map contains all skills related to the fishing profession.
	 * @return A {@code Map} where the key is the skill ID and the value is a {@code SkillLearn} object.
	 */
	public Map<Integer, SkillLearn> getFishingSkillTree()
	{
		return _fishingSkillTree;
	}
	
	/**
	 * Retrieves the skill tree for pledges.<br>
	 * This method returns a map of all skills associated with the pledge system.
	 * @return A {@code Map} where the key is an {@code Integer} and the value is a {@code SkillLearn} object.
	 */
	public Map<Integer, SkillLearn> getPledgeSkillTree()
	{
		return _pledgeSkillTree;
	}
	
	/**
	 * Retrieves the skill tree for sub-classes.<br>
	 * This method returns a map of all skills associated with sub-class progression.
	 * @return A {@code Map} where the key is an {@code Integer} and the value is a {@code SkillLearn} object.
	 */
	public Map<Integer, SkillLearn> getSubClassSkillTree()
	{
		return _subClassSkillTree;
	}
	
	/**
	 * Retrieves the skill tree for sub-pledge classes.<br>
	 * This method returns a map of skills associated with specific sub-pledge types.
	 * @return A {@code Map} where the key is an {@code Integer} and the value is a {@code SkillLearn} object.
	 */
	public Map<Integer, SkillLearn> getSubPledgeSkillTree()
	{
		return _subPledgeSkillTree;
	}
	
	/**
	 * Retrieves the skill tree for transformations.<br>
	 * This method returns a map of transformation skills.
	 * @return A {@code Map} where the key is an {@code Integer} and the value is a {@code SkillLearn} object.
	 */
	public Map<Integer, SkillLearn> getTransformSkillTree()
	{
		return _transformSkillTree;
	}
	
	/**
	 * Retrieves the skill tree for Noble characters.<br>
	 * This method maps skill IDs to their corresponding {@code Skill} objects.<br>
	 * It uses data from the internal noble skill tree configuration.
	 * @return A {@code Map} where the key is the skill ID and the value is the {@code Skill}.
	 */
	public Map<Integer, Skill> getNobleSkillTree()
	{
		final Map<Integer, Skill> tree = new HashMap<>();
		final SkillData st = SkillData.getInstance();
		for (Entry<Integer, SkillLearn> e : _nobleSkillTree.entrySet())
		{
			tree.put(e.getKey(), st.getSkill(e.getValue().getSkillId(), e.getValue().getSkillLevel()));
		}
		
		return tree;
	}
	
	/**
	 * Retrieves the skill tree for heroes.<br>
	 * This method maps unique identifiers to {@code Skill} objects.<br>
	 * It populates the map using data from the internal hero skill tree.
	 * @return A {@code Map} containing the hero skills.
	 */
	public Map<Integer, Skill> getHeroSkillTree()
	{
		final Map<Integer, Skill> tree = new HashMap<>();
		final SkillData st = SkillData.getInstance();
		for (Entry<Integer, SkillLearn> e : _heroSkillTree.entrySet())
		{
			tree.put(e.getKey(), st.getSkill(e.getValue().getSkillId(), e.getValue().getSkillLevel()));
		}
		
		return tree;
	}
	
	/**
	 * Retrieves the Game Master skill tree.<br>
	 * This method maps skill IDs to their corresponding {@code Skill} objects.<br>
	 * It uses data from the internal game master skill tree configuration.
	 * @return A {@code Map} where the key is the skill ID and the value is the {@code Skill}.
	 */
	public Map<Integer, Skill> getGMSkillTree()
	{
		final Map<Integer, Skill> tree = new HashMap<>();
		final SkillData st = SkillData.getInstance();
		for (Entry<Integer, SkillLearn> e : _gameMasterSkillTree.entrySet())
		{
			tree.put(e.getKey(), st.getSkill(e.getValue().getSkillId(), e.getValue().getSkillLevel()));
		}
		
		return tree;
	}
	
	/**
	 * Retrieves the Game Master Aura skill tree.<br>
	 * This method maps skill IDs to their corresponding {@code Skill} objects.<br>
	 * It uses data from the internal game master aura configuration.
	 * @return A {@code Map} where the key is an {@code Integer} ID and the value is a {@code Skill}.
	 */
	public Map<Integer, Skill> getGMAuraSkillTree()
	{
		final Map<Integer, Skill> tree = new HashMap<>();
		final SkillData st = SkillData.getInstance();
		for (Entry<Integer, SkillLearn> e : _gameMasterAuraSkillTree.entrySet())
		{
			tree.put(e.getKey(), st.getSkill(e.getValue().getSkillId(), e.getValue().getSkillLevel()));
		}
		
		return tree;
	}
	
	/**
	 * Retrieves the list of skills available to a specific player.<br>
	 * This method filters skills based on the player's class and other criteria.
	 * @param player The {@code Player} object representing the current user.
	 * @param playerClass The {@code PlayerClass} of the character.
	 * @param includeByFs Whether to include skills granted by faction status.
	 * @param includeAutoGet Whether to include skills that are automatically acquired.
	 * @return A {@code Collection} of {@code SkillLearn} objects available to the player.
	 */
	public Collection<SkillLearn> getAvailableSkills(Player player, PlayerClass playerClass, boolean includeByFs, boolean includeAutoGet)
	{
		return getAvailableSkills(player, playerClass, includeByFs, includeAutoGet, true, player.getSkills());
	}
	
	/**
	 * Retrieves a collection of skills that the player is currently able to learn.<br>
	 * This method filters the class skill tree based on various requirements and flags.
	 * @param player The {@code Player} object representing the current user.
	 * @param playerClass The {@code PlayerClass} of the character.
	 * @param includeByFs Whether to include skills learned via Forgotten Scrolls.
	 * @param includeAutoGet Whether to include skills that are automatically granted.
	 * @param includeRequiredItems Whether to include skills that require specific items.
	 * @param existingSkills A map of the {@code Skill} IDs and their current levels for the player.
	 * @return A {@code Collection} of {@code SkillLearn} objects available for learning.
	 */
	private Collection<SkillLearn> getAvailableSkills(Player player, PlayerClass playerClass, boolean includeByFs, boolean includeAutoGet, boolean includeRequiredItems, Map<Integer, Skill> existingSkills)
	{
		final List<SkillLearn> result = new ArrayList<>();
		final Map<Integer, SkillLearn> skills = getCompleteClassSkillTree(playerClass);
		if (skills.isEmpty())
		{
			// The Skill Tree for this class is undefined.
			LOGGER.warning(getClass().getSimpleName() + ": Skilltree for class " + playerClass + " is not defined!");
			return result;
		}
		
		for (SkillLearn skill : skills.values())
		{
			final int skillId = skill.getSkillId();
			if (((skillId == CommonSkill.DIVINE_INSPIRATION.getId()) && (!PlayerConfig.AUTO_LEARN_DIVINE_INSPIRATION && includeAutoGet) && !player.isGM()))
			{
				continue;
			}
			
			final boolean isAutoGet = skill.isAutoGet();
			final boolean learnedByFs = skill.isLearnedByFS();
			if (((!includeAutoGet || !isAutoGet) && !skill.isLearnedByNpc() && (!includeByFs || !learnedByFs)) || (player.getLevel() < skill.getGetLevel()))
			{
				continue;
			}
			
			// Forgotten Scroll requirements checked above.
			if (!includeRequiredItems && !skill.getRequiredItems().isEmpty() && !learnedByFs)
			{
				continue;
			}
			
			final Skill oldSkill = existingSkills.get(skillId);
			if (oldSkill != null)
			{
				if (oldSkill.getLevel() == (skill.getSkillLevel() - 1))
				{
					result.add(skill);
				}
			}
			else if (skill.getSkillLevel() == 1)
			{
				result.add(skill);
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves all skills that a specific player is currently able to learn.<br>
	 * This method calculates the full list of available skills based on various filters.<br>
	 * It handles complex dependencies where learning one skill may unlock or remove others.
	 * @param player The {@code Player} object for whom the skills are being checked.
	 * @param playerClass The {@code PlayerClass} of the character.
	 * @param includeByFs Whether to include skills that can be learned via followers.
	 * @param includeAutoGet Whether to include skills that are automatically granted.
	 * @param includeRequiredItems Whether to include skills that require specific items.
	 * @return A {@code Collection} of all available {@code Skill} objects.
	 */
	public Collection<Skill> getAllAvailableSkills(Player player, PlayerClass playerClass, boolean includeByFs, boolean includeAutoGet, boolean includeRequiredItems)
	{
		final Map<Integer, Skill> result = new HashMap<>();
		for (Skill skill : player.getSkills().values())
		{
			// Adding only skills that can be learned by the player.
			if (isSkillAllowed(player, skill))
			{
				result.put(skill.getId(), skill);
			}
		}
		
		// Keep learning skills until no more are available.
		Collection<SkillLearn> learnableSkills;
		Collection<SkillLearn> previousLearnableSkills = null;
		while (true)
		{
			learnableSkills = getAvailableSkills(player, playerClass, includeByFs, includeAutoGet, includeRequiredItems, result);
			if (learnableSkills.isEmpty())
			{
				break;
			}
			
			// Break if no new skills became learnable since last iteration.
			if (learnableSkills.equals(previousLearnableSkills))
			{
				break;
			}
			
			for (SkillLearn skillLearn : learnableSkills)
			{
				final Skill skill = SkillData.getInstance().getSkill(skillLearn.getSkillId(), skillLearn.getSkillLevel());
				result.put(skill.getId(), skill);
			}
			
			// Store reference for convergence check.
			previousLearnableSkills = learnableSkills;
		}
		
		return result.values();
	}
	
	/**
	 * Retrieves a list of skills that the player can automatically learn.<br>
	 * This method checks class, race, and level requirements for auto-get skills.<br>
	 * It also handles skill removal logic based on current known skills.
	 * @param player The {@code Player} object to check for available skills.
	 * @return A {@code List} of {@code SkillLearn} objects that the player can currently acquire.
	 */
	public List<SkillLearn> getAvailableAutoGetSkills(Player player)
	{
		final List<SkillLearn> result = new ArrayList<>();
		final PlayerClass playerClassId = player.getPlayerClass();
		final Map<Integer, SkillLearn> skills = getCompleteClassSkillTree(playerClassId);
		if (skills.isEmpty())
		{
			// The Skill Tree for this class is undefined, so we return an empty list.
			LOGGER.warning(getClass().getSimpleName() + ": Skill Tree for this class Id(" + playerClassId + ") is not defined!");
			return result;
		}
		
		final Race race = player.getRace();
		for (SkillLearn skill : skills.values())
		{
			if (!skill.getRaces().isEmpty() && !skill.getRaces().contains(race))
			{
				continue;
			}
			
			if (skill.isAutoGet() && (player.getLevel() >= skill.getGetLevel()))
			{
				final Skill oldSkill = player.getSkills().get(skill.getSkillId());
				if (oldSkill != null)
				{
					if (oldSkill.getLevel() < skill.getSkillLevel())
					{
						result.add(skill);
					}
				}
				else
				{
					result.add(skill);
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves a list of fishing skills that the player is eligible to learn.<br>
	 * This method filters the global fishing skill tree based on the player's race and current level.<br>
	 * It also checks if the player meets the requirements for NPC-learned skills.
	 * @param player The {@code Player} object used to check race, level, and current skills.
	 * @return A {@code List} of {@code SkillLearn} objects available to the player.
	 */
	public List<SkillLearn> getAvailableFishingSkills(Player player)
	{
		final List<SkillLearn> result = new ArrayList<>();
		final Race playerRace = player.getRace();
		for (SkillLearn skill : _fishingSkillTree.values())
		{
			// If skill is Race specific and the player's race isn't allowed, skip it.
			final Set<Race> skillRaces = skill.getRaces();
			if (!skillRaces.isEmpty() && !skillRaces.contains(playerRace))
			{
				continue;
			}
			
			if (skill.isLearnedByNpc() && (player.getLevel() >= skill.getGetLevel()))
			{
				final Skill oldSkill = player.getSkills().get(skill.getSkillId());
				if (oldSkill != null)
				{
					if (oldSkill.getLevel() == (skill.getSkillLevel() - 1))
					{
						result.add(skill);
					}
				}
				else if (skill.getSkillLevel() == 1)
				{
					result.add(skill);
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves the list of collect skills that a player can currently learn.<br>
	 * It checks if the player already knows the previous level or has no knowledge of the skill.
	 * @param player The {@code Player} object to check for available skills.
	 * @return A {@code List} of {@code SkillLearn} objects representing learnable skills.
	 */
	public List<SkillLearn> getAvailableCollectSkills(Player player)
	{
		final List<SkillLearn> result = new ArrayList<>();
		for (SkillLearn skill : _collectSkillTree.values())
		{
			final Skill oldSkill = player.getSkills().get(skill.getSkillId());
			if (oldSkill != null)
			{
				if (oldSkill.getLevel() == (skill.getSkillLevel() - 1))
				{
					result.add(skill);
				}
			}
			else if (skill.getSkillLevel() == 1)
			{
				result.add(skill);
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves a list of transfer skills available to a specific player.<br>
	 * It checks the skill tree associated with the player's {@code PlayerClass}.<br>
	 * Only skills that the player does not already know are included in the result.
	 * @param player The {@code Player} object used to check current known skills and class type.
	 * @return A {@code List} of {@code SkillLearn} objects representing available transfer skills.
	 */
	public List<SkillLearn> getAvailableTransferSkills(Player player)
	{
		final List<SkillLearn> result = new ArrayList<>();
		PlayerClass playerClass = player.getPlayerClass();
		
		// If new classes are implemented over 3rd class, a different way should be implemented.
		if (playerClass.level() == 3)
		{
			playerClass = playerClass.getParent();
		}
		
		if (!_transferSkillTrees.containsKey(playerClass))
		{
			return result;
		}
		
		for (SkillLearn skill : _transferSkillTrees.get(playerClass).values())
		{
			// If player doesn't know this transfer skill:
			if (player.getKnownSkill(skill.getSkillId()) == null)
			{
				result.add(skill);
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves a list of transform skills that the player is eligible to learn.<br>
	 * It checks if the player meets the required level and race requirements.<br>
	 * It also verifies if the player has already learned the previous skill level.
	 * @param player The {@code Player} object used to check current stats and skills.
	 * @return A {@code List} of {@code SkillLearn} objects available for the player.
	 */
	public List<SkillLearn> getAvailableTransformSkills(Player player)
	{
		final List<SkillLearn> result = new ArrayList<>();
		final Race race = player.getRace();
		for (SkillLearn skill : _transformSkillTree.values())
		{
			final Set<Race> skillRaces = skill.getRaces();
			if ((player.getLevel() >= skill.getGetLevel()) && (skillRaces.isEmpty() || skillRaces.contains(race)))
			{
				final Skill oldSkill = player.getSkills().get(skill.getSkillId());
				if (oldSkill != null)
				{
					if (oldSkill.getLevel() == (skill.getSkillLevel() - 1))
					{
						result.add(skill);
					}
				}
				else if (skill.getSkillLevel() == 1)
				{
					result.add(skill);
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves the list of skills available for a specific clan to learn.<br>
	 * It filters out residential skills and checks if the clan meets the required level.<br>
	 * Only skills that are ready to be learned based on current skill levels are included.
	 * @param clan The {@code Clan} object used to check requirements and current skills.
	 * @return A {@code List} of {@code SkillLearn} objects available for the clan.
	 */
	public List<SkillLearn> getAvailablePledgeSkills(Clan clan)
	{
		final List<SkillLearn> result = new ArrayList<>();
		for (SkillLearn skill : _pledgeSkillTree.values())
		{
			if (!skill.isResidencialSkill() && (clan.getLevel() >= skill.getGetLevel()))
			{
				final Skill oldSkill = clan.getSkills().get(skill.getSkillId());
				if (oldSkill != null)
				{
					if ((oldSkill.getLevel() + 1) == skill.getSkillLevel())
					{
						result.add(skill);
					}
				}
				else if (skill.getSkillLevel() == 1)
				{
					result.add(skill);
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves the maximum pledge skills for a specific clan.<br>
	 * It checks if the clan meets the required level to learn each skill.<br>
	 * The method also considers sub-pledge skills if requested.
	 * @param clan The {@code Clan} object to check for skills.
	 * @param includeSquad Whether to include sub-pledge skills in the result.
	 * @return A map of skill IDs and their corresponding {@code SkillLearn} data.
	 */
	public Map<Integer, SkillLearn> getMaxPledgeSkills(Clan clan, boolean includeSquad)
	{
		final Map<Integer, SkillLearn> result = new HashMap<>();
		for (SkillLearn skill : _pledgeSkillTree.values())
		{
			if (!skill.isResidencialSkill() && (clan.getLevel() >= skill.getGetLevel()))
			{
				final Skill oldSkill = clan.getSkills().get(skill.getSkillId());
				if ((oldSkill == null) || (oldSkill.getLevel() < skill.getSkillLevel()))
				{
					result.put(skill.getSkillId(), skill);
				}
			}
		}
		
		if (includeSquad)
		{
			for (SkillLearn skill : _subPledgeSkillTree.values())
			{
				if ((clan.getLevel() >= skill.getGetLevel()))
				{
					final Skill oldSkill = clan.getSkills().get(skill.getSkillId());
					if ((oldSkill == null) || (oldSkill.getLevel() < skill.getSkillLevel()))
					{
						result.put(skill.getSkillId(), skill);
					}
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves the list of sub-pledge skills available for a specific clan.<br>
	 * It checks if the {@code Clan} level meets the required skill level.<br>
	 * It also verifies if the skill is learnable based on current conditions.
	 * @param clan The {@code Clan} object to check for available skills.
	 * @return A {@code List} of {@code SkillLearn} objects that the clan can currently learn.
	 */
	public List<SkillLearn> getAvailableSubPledgeSkills(Clan clan)
	{
		final List<SkillLearn> result = new ArrayList<>();
		for (SkillLearn skill : _subPledgeSkillTree.values())
		{
			if ((clan.getLevel() >= skill.getGetLevel()) && clan.isLearnableSubSkill(skill.getSkillId(), skill.getSkillLevel()))
			{
				result.add(skill);
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves the list of subclass skills that a player can currently learn.<br>
	 * It checks if the skill is at level 1 and not yet learned, or if the player has already learned the previous level.
	 * @param player The {@code Player} object to check for available skills.
	 * @return A {@code List} of {@code SkillLearn} objects that are ready to be learned.
	 */
	public List<SkillLearn> getAvailableSubClassSkills(Player player)
	{
		final List<SkillLearn> result = new ArrayList<>();
		for (SkillLearn skill : _subClassSkillTree.values())
		{
			if (player.getLevel() >= skill.getGetLevel())
			{
				List<SubClassData> subClassConds = null;
				for (SubClassHolder subClass : player.getSubClasses().values())
				{
					subClassConds = skill.getSubClassConditions();
					if (!subClassConds.isEmpty() && (subClass.getClassIndex() <= subClassConds.size()) && (subClass.getClassIndex() == subClassConds.get(subClass.getClassIndex() - 1).getSlot()) && (subClassConds.get(subClass.getClassIndex() - 1).getLvl() <= subClass.getLevel()))
					{
						final Skill oldSkill = player.getSkills().get(skill.getSkillId());
						if (oldSkill != null)
						{
							if (oldSkill.getLevel() == (skill.getSkillLevel() - 1))
							{
								result.add(skill);
							}
						}
						else if (skill.getSkillLevel() == 1)
						{
							result.add(skill);
						}
					}
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves a list of residential skills for a specific residence.<br>
	 * This method filters the pledge skill tree to find skills that are marked as residential.<br>
	 * It checks if the provided {@code residenceId} is associated with each skill.
	 * @param residenceId The unique identifier of the residence to check.
	 * @return A {@code List} of {@code SkillLearn} objects matching the criteria.
	 */
	public List<SkillLearn> getAvailableResidentialSkills(int residenceId)
	{
		final List<SkillLearn> result = new ArrayList<>();
		for (SkillLearn skill : _pledgeSkillTree.values())
		{
			if (skill.isResidencialSkill() && skill.getResidenceIds().contains(residenceId))
			{
				result.add(skill);
			}
		}
		
		return result;
	}
	
	/**
	 * Retrieves a specific {@code SkillLearn} object based on the provided type and parameters.<br>
	 * This method identifies the correct skill tree category to search for the requested data.
	 * @param skillType The category of the skill to retrieve.
	 * @param id The unique identifier for the skill.
	 * @param lvl The level of the skill.
	 * @param player The {@code Player} instance used to determine class-specific requirements.
	 * @return The corresponding {@code SkillLearn} object or {@code null} if not found.
	 */
	public SkillLearn getSkillLearn(AcquireSkillType skillType, int id, int lvl, Player player)
	{
		SkillLearn sl = null;
		switch (skillType)
		{
			case CLASS:
			{
				sl = getClassSkill(id, lvl, player.getLearningClass());
				break;
			}
			case TRANSFORM:
			{
				sl = getTransformSkill(id, lvl);
				break;
			}
			case FISHING:
			{
				sl = getFishingSkill(id, lvl);
				break;
			}
			case PLEDGE:
			{
				sl = getPledgeSkill(id, lvl);
				break;
			}
			case SUBPLEDGE:
			{
				sl = getSubPledgeSkill(id, lvl);
				break;
			}
			case TRANSFER:
			{
				sl = getTransferSkill(id, lvl, player.getPlayerClass());
				break;
			}
			case SUBCLASS:
			{
				sl = getSubClassSkill(id, lvl);
				break;
			}
			case COLLECT:
			{
				sl = getCollectSkill(id, lvl);
				break;
			}
		}
		
		return sl;
	}
	
	/**
	 * Retrieves a specific transform skill based on its unique identifier and level.<br>
	 * This method looks up the data in the internal transformation skill tree map.
	 * @param id The unique identification number of the skill.
	 * @param lvl The current level of the skill.
	 * @return The {@code SkillLearn} object corresponding to the provided ID and level.
	 */
	public SkillLearn getTransformSkill(int id, int lvl)
	{
		return _transformSkillTree.get(getSkillHashCode(id, lvl));
	}
	
	/**
	 * Retrieves a specific skill learn object based on the provided parameters.<br>
	 * This method looks up the skill within the complete class tree for the given {@code PlayerClass}.
	 * @param id The unique identifier of the skill.
	 * @param lvl The level of the skill.
	 * @param playerClass The class of the player.
	 * @return The {@code SkillLearn} object corresponding to the skill, or {@code null} if not found.
	 */
	public SkillLearn getClassSkill(int id, int lvl, PlayerClass playerClass)
	{
		return getCompleteClassSkillTree(playerClass).get(getSkillHashCode(id, lvl));
	}
	
	/**
	 * Retrieves a specific fishing skill from the loaded tree.<br>
	 * It uses a unique hash based on the provided ID and level.
	 * @param id The unique identifier for the skill.
	 * @param lvl The level of the skill to retrieve.
	 * @return The {@code SkillLearn} object corresponding to the input parameters.
	 */
	public SkillLearn getFishingSkill(int id, int lvl)
	{
		return _fishingSkillTree.get(getSkillHashCode(id, lvl));
	}
	
	/**
	 * Retrieves a specific skill from the pledge skill tree.<br>
	 * It uses the provided ID and level to find the correct entry.
	 * @param id The unique identifier for the skill.
	 * @param lvl The level of the skill.
	 * @return The {@code SkillLearn} object associated with the given parameters, or {@code null} if not found.
	 */
	public SkillLearn getPledgeSkill(int id, int lvl)
	{
		return _pledgeSkillTree.get(getSkillHashCode(id, lvl));
	}
	
	/**
	 * Retrieves a specific skill from the sub-pledge tree.<br>
	 * It uses the unique hash code generated by the provided ID and level.
	 * @param id The unique identifier for the skill.
	 * @param lvl The level of the skill.
	 * @return The {@code SkillLearn} object associated with the given parameters, or {@code null} if not found.
	 */
	public SkillLearn getSubPledgeSkill(int id, int lvl)
	{
		return _subPledgeSkillTree.get(getSkillHashCode(id, lvl));
	}
	
	/**
	 * Retrieves a specific skill from the transfer tree based on the player's parent class.<br>
	 * This method checks if the current {@code PlayerClass} has a valid parent and returns the corresponding skill data.
	 * @param id The unique identifier for the skill.
	 * @param lvl The level of the skill to retrieve.
	 * @param playerClass The class of the player currently being checked.
	 * @return The {@code SkillLearn} object if found, or {@code null} if it does not exist.
	 */
	public SkillLearn getTransferSkill(int id, int lvl, PlayerClass playerClass)
	{
		if (playerClass.getParent() != null)
		{
			final PlayerClass parentId = playerClass.getParent();
			final Map<Integer, SkillLearn> skillData = _transferSkillTrees.get(parentId);
			if (skillData != null)
			{
				return skillData.get(getSkillHashCode(id, lvl));
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves a specific skill from the sub-class skill tree.<br>
	 * It uses the unique hash code generated by the provided ID and level.
	 * @param id The unique identifier for the skill.
	 * @param lvl The required level of the skill.
	 * @return The {@code SkillLearn} object corresponding to the given parameters or {@code null}.
	 */
	public SkillLearn getSubClassSkill(int id, int lvl)
	{
		return _subClassSkillTree.get(getSkillHashCode(id, lvl));
	}
	
	/**
	 * Retrieves a specific skill from the common skill tree.<br>
	 * It uses the unique hash code generated by the provided ID and level.
	 * @param id The unique identifier for the skill.
	 * @param lvl The level of the skill.
	 * @return The {@code SkillLearn} object associated with the given parameters, or {@code null} if not found.
	 */
	public SkillLearn getCommonSkill(int id, int lvl)
	{
		return _commonSkillTree.get(getSkillHashCode(id, lvl));
	}
	
	/**
	 * Retrieves a specific skill from the collection tree.<br>
	 * This method looks up the skill using its unique hash code.
	 * @param id The unique identifier for the skill.
	 * @param lvl The level of the skill.
	 * @return The {@code SkillLearn} object corresponding to the provided ID and level.
	 */
	public SkillLearn getCollectSkill(int id, int lvl)
	{
		return _collectSkillTree.get(getSkillHashCode(id, lvl));
	}
	
	/**
	 * Calculates the minimum level required to learn a new skill from a specific tree.<br>
	 * It checks all skills in the {@code skillTree} that are learned via NPC.<br>
	 * The method returns the highest required level among those skills.<br>
	 * If no such skills exist or the tree is empty, it returns 0.
	 * @param player The {@code Player} object to check current level against.
	 * @param skillTree A {@code Map} containing the {@code SkillLearn} data for the tree.
	 * @return The minimum required level as an {@code int}.
	 */
	public int getMinLevelForNewSkill(Player player, Map<Integer, SkillLearn> skillTree)
	{
		int minLevel = 0;
		if (skillTree.isEmpty())
		{
			LOGGER.warning(getClass().getSimpleName() + ": SkillTree is not defined for getMinLevelForNewSkill!");
		}
		else
		{
			for (SkillLearn s : skillTree.values())
			{
				final int getLevel = s.getGetLevel();
				if (s.isLearnedByNpc() && (player.getLevel() < getLevel) && ((minLevel == 0) || (minLevel > getLevel)))
				{
					minLevel = getLevel;
				}
			}
		}
		
		return minLevel;
	}
	
	/**
	 * Checks if a specific skill belongs to the hero skill tree.<br>
	 * It verifies the existence of the skill in the internal data map.
	 * @param skillId The unique identifier for the skill.
	 * @param skillLevel The current level of the skill.
	 * @return {@code true} if the skill is a hero skill, {@code false} otherwise.
	 */
	public boolean isHeroSkill(int skillId, int skillLevel)
	{
		if (_heroSkillTree.containsKey(getSkillHashCode(skillId, skillLevel)))
		{
			return true;
		}
		
		for (SkillLearn skill : _heroSkillTree.values())
		{
			if ((skill.getSkillId() == skillId) && (skillLevel == -1))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if a specific skill belongs to the Game Master skill tree.<br>
	 * This method verifies both standard skills and aura skills.
	 * @param skillId The unique identifier for the skill.
	 * @param skillLevel The current level of the skill.
	 * @return {@code true} if the skill is part of a Game Master tree, otherwise {@code false}.
	 */
	public boolean isGMSkill(int skillId, int skillLevel)
	{
		if (skillLevel <= 0)
		{
			return _gameMasterSkillTree.values().stream().anyMatch(s -> s.getSkillId() == skillId) //
				|| _gameMasterAuraSkillTree.values().stream().anyMatch(s -> s.getSkillId() == skillId);
		}
		
		final int hashCode = getSkillHashCode(skillId, skillLevel);
		return _gameMasterSkillTree.containsKey(hashCode) || _gameMasterAuraSkillTree.containsKey(hashCode);
	}
	
	/**
	 * Checks if a specific skill belongs to the pledge or sub-pledge tree.<br>
	 * This method verifies the skill by its unique hash code.
	 * @param skillId The unique identifier of the skill.
	 * @param skillLevel The current level of the skill.
	 * @return {@code true} if the skill is part of a pledge tree, {@code false} otherwise.
	 */
	public boolean isClanSkill(int skillId, int skillLevel)
	{
		final int hashCode = getSkillHashCode(skillId, skillLevel);
		return _pledgeSkillTree.containsKey(hashCode) || _subPledgeSkillTree.containsKey(hashCode);
	}
	
	/**
	 * Adds specific skills to a {@code Player} object.<br>
	 * This method grants skills based on the Game Master skill trees.<br>
	 * It determines which tree to use based on the {@code auraSkills} flag.
	 * @param gmchar The {@code Player} receiving the skills.
	 * @param auraSkills If {@code true}, uses the GM Aura skill tree; otherwise, uses the standard GM skill tree.
	 */
	public void addSkills(Player gmchar, boolean auraSkills)
	{
		final Collection<SkillLearn> skills = auraSkills ? _gameMasterAuraSkillTree.values() : _gameMasterSkillTree.values();
		final SkillData st = SkillData.getInstance();
		for (SkillLearn sl : skills)
		{
			gmchar.addSkill(st.getSkill(sl.getSkillId(), sl.getSkillLevel()), false); // Don't Save GM skills to database.
		}
	}
	
	/**
	 * Initializes the internal hash code arrays for skills.<br>
	 * This method populates {@code _skillsByClassIdHashCodes}, {@code _skillsByRaceHashCodes}, and {@code _allSkillsHashCodes}.<br>
	 * It processes class-specific, race-specific, and general skill trees to organize them by hash codes.
	 */
	private void generateCheckArrays()
	{
		int index;
		int[] skillHashes;
		
		// Class-specific skills.
		Map<Integer, SkillLearn> skillLearnMap;
		final Set<PlayerClass> playerClassSet = _classSkillTrees.keySet();
		_skillsByClassIdHashCodes = new HashMap<>(playerClassSet.size());
		for (PlayerClass playerClass : playerClassSet)
		{
			index = 0;
			skillLearnMap = new HashMap<>(getCompleteClassSkillTree(playerClass));
			skillHashes = new int[skillLearnMap.size()];
			for (int skillHash : skillLearnMap.keySet())
			{
				skillHashes[index++] = skillHash;
			}
			
			skillLearnMap.clear();
			Arrays.sort(skillHashes);
			_skillsByClassIdHashCodes.put(playerClass.getId(), skillHashes);
		}
		
		// Race-specific skills from Fishing and Transformation skill trees.
		final List<Integer> skillHashList = new ArrayList<>();
		_skillsByRaceHashCodes = new HashMap<>(Race.values().length);
		for (Race race : Race.values())
		{
			for (SkillLearn skillLearn : _fishingSkillTree.values())
			{
				if (skillLearn.getRaces().contains(race))
				{
					skillHashList.add(getSkillHashCode(skillLearn.getSkillId(), skillLearn.getSkillLevel()));
				}
			}
			
			for (SkillLearn skillLearn : _transformSkillTree.values())
			{
				if (skillLearn.getRaces().contains(race))
				{
					skillHashList.add(getSkillHashCode(skillLearn.getSkillId(), skillLearn.getSkillLevel()));
				}
			}
			
			index = 0;
			skillHashes = new int[skillHashList.size()];
			for (int skillHash : skillHashList)
			{
				skillHashes[index++] = skillHash;
			}
			
			Arrays.sort(skillHashes);
			_skillsByRaceHashCodes.put(race.ordinal(), skillHashes);
			skillHashList.clear();
		}
		
		// Skills available for all classes and races.
		for (SkillLearn skillLearn : _commonSkillTree.values())
		{
			if (skillLearn.getRaces().isEmpty())
			{
				skillHashList.add(getSkillHashCode(skillLearn.getSkillId(), skillLearn.getSkillLevel()));
			}
		}
		
		for (SkillLearn skillLearn : _fishingSkillTree.values())
		{
			if (skillLearn.getRaces().isEmpty())
			{
				skillHashList.add(getSkillHashCode(skillLearn.getSkillId(), skillLearn.getSkillLevel()));
			}
		}
		
		for (SkillLearn skillLearn : _transformSkillTree.values())
		{
			if (skillLearn.getRaces().isEmpty())
			{
				skillHashList.add(getSkillHashCode(skillLearn.getSkillId(), skillLearn.getSkillLevel()));
			}
		}
		
		for (SkillLearn skillLearn : _collectSkillTree.values())
		{
			skillHashList.add(getSkillHashCode(skillLearn.getSkillId(), skillLearn.getSkillLevel()));
		}
		
		_allSkillsHashCodes = new int[skillHashList.size()];
		int hashIndex = 0;
		for (int skillHash : skillHashList)
		{
			_allSkillsHashCodes[hashIndex++] = skillHash;
		}
		
		Arrays.sort(_allSkillsHashCodes);
	}
	
	/**
	 * Checks if a specific skill is allowed for the given player.<br>
	 * This method verifies if the skill belongs to the player's class, race, or other valid categories.<br>
	 * It also handles special cases like GM skills and excluded skills.
	 * @param player The {@code Player} object to check.
	 * @param skill The {@code Skill} object to validate.
	 * @return {@code true} if the skill is allowed, otherwise {@code false}.
	 */
	public boolean isSkillAllowed(Player player, Skill skill)
	{
		if (skill.isExcludedFromCheck())
		{
			return true;
		}
		
		if (player.isGM() && skill.isGMSkill())
		{
			return true;
		}
		
		// Prevent accidental skill remove during reload.
		if (_loading)
		{
			return true;
		}
		
		final int skillId = skill.getId();
		final int maxLevel = SkillData.getInstance().getMaxLevel(skillId);
		final int minLevel = Math.min(skill.getLevel(), maxLevel);
		final int hashCode = getSkillHashCode(skillId, minLevel);
		if (Arrays.binarySearch(_skillsByClassIdHashCodes.get(player.getPlayerClass().getId()), hashCode) >= 0)
		{
			return true;
		}
		
		if (Arrays.binarySearch(_skillsByRaceHashCodes.get(player.getRace().ordinal()), hashCode) >= 0)
		{
			return true;
		}
		
		if (Arrays.binarySearch(_allSkillsHashCodes, hashCode) >= 0)
		{
			return true;
		}
		
		// Exclude Transfer Skills from this check.
		return getTransferSkill(skillId, minLevel, player.getPlayerClass()) != null;
	}
	
	/**
	 * Logs the total count of loaded skills for all tree types.<br>
	 * This method provides a summary of data loaded into the {@code SkillTreeData} class.<br>
	 * It prints information about classes, races, and special skill categories to the logger.
	 */
	private void report()
	{
		int classSkillTreeCount = 0;
		for (Map<Integer, SkillLearn> classSkillTree : _classSkillTrees.values())
		{
			classSkillTreeCount += classSkillTree.size();
		}
		
		int trasferSkillTreeCount = 0;
		for (Map<Integer, SkillLearn> trasferSkillTree : _transferSkillTrees.values())
		{
			trasferSkillTreeCount += trasferSkillTree.size();
		}
		
		int dwarvenOnlyFishingSkillCount = 0;
		for (SkillLearn fishSkill : _fishingSkillTree.values())
		{
			if (fishSkill.getRaces().contains(Race.DWARF))
			{
				dwarvenOnlyFishingSkillCount++;
			}
		}
		
		int resSkillCount = 0;
		for (SkillLearn pledgeSkill : _pledgeSkillTree.values())
		{
			if (pledgeSkill.isResidencialSkill())
			{
				resSkillCount++;
			}
		}
		
		final String className = getClass().getSimpleName();
		LOGGER.info(className + ": Loaded " + classSkillTreeCount + " Class Skills for " + _classSkillTrees.size() + " class skill trees.");
		LOGGER.info(className + ": Loaded " + _subClassSkillTree.size() + " sub-class skills.");
		LOGGER.info(className + ": Loaded " + trasferSkillTreeCount + " transfer skills for " + _transferSkillTrees.size() + " transfer skill trees.");
		LOGGER.info(className + ": Loaded " + _fishingSkillTree.size() + " fishing skills, " + dwarvenOnlyFishingSkillCount + " Dwarven only fishing skills.");
		LOGGER.info(className + ": Loaded " + _collectSkillTree.size() + " collect skills.");
		LOGGER.info(className + ": Loaded " + _pledgeSkillTree.size() + " clan skills, " + (_pledgeSkillTree.size() - resSkillCount) + " for clan and " + resSkillCount + " residential.");
		LOGGER.info(className + ": Loaded " + _subPledgeSkillTree.size() + " sub-pledge skills.");
		LOGGER.info(className + ": Loaded " + _transformSkillTree.size() + " transform skills.");
		LOGGER.info(className + ": Loaded " + _nobleSkillTree.size() + " noble skills.");
		LOGGER.info(className + ": Loaded " + _heroSkillTree.size() + " hero skills.");
		LOGGER.info(className + ": Loaded " + _gameMasterSkillTree.size() + " game master skills.");
		LOGGER.info(className + ": Loaded " + _gameMasterAuraSkillTree.size() + " game master aura skills.");
		final int commonSkills = _commonSkillTree.size();
		if (commonSkills > 0)
		{
			LOGGER.info(className + ": Loaded " + commonSkills + " common skills.");
		}
	}
	
	/**
	 * Retrieves the singleton instance of {@code SkillTreeData}.<br>
	 * This method provides a global access point to the skill tree data.
	 * @return The single instance of {@code SkillTreeData}.
	 */
	public static SkillTreeData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	/**
	 * Singleton holder for the SkillTreesData class.
	 */
	private static class SingletonHolder
	{
		protected static final SkillTreeData INSTANCE = new SkillTreeData();
	}
}
