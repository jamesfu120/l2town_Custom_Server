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
package org.l2jmobius.tools.editor.item.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import org.l2jmobius.tools.editor.item.model.ItemCapsuleRecord;
import org.l2jmobius.tools.editor.item.model.ItemConditionRecord;
import org.l2jmobius.tools.editor.item.model.ItemSetProperty;
import org.l2jmobius.tools.editor.item.model.ItemSetProperty.Category;
import org.l2jmobius.tools.editor.item.model.ItemSetProperty.Kind;
import org.l2jmobius.tools.editor.item.model.ItemSkillRecord;
import org.l2jmobius.tools.editor.item.model.ItemStatRecord;
import org.l2jmobius.tools.editor.npc.util.NpcXmlUtil;

/**
 * Inspects and surgically updates one item XML fragment without rebuilding unrelated source text.
 * @author BazookaRpm
 */
public final class ItemStructuredEditor
{
	private static final List<String> MATERIAL_TYPES = values("ADAMANTAITE,BLOOD_STEEL,BONE,BRONZE,CHRYSOLITE,CLOTH,COBWEB,COTTON,CRYSTAL,DAMASCUS,DYESTUFF,FINE_STEEL,FISH,GOLD,HORN,LEATHER,LIQUID,MITHRIL,ORIHARUKON,PAPER,SCALE_OF_DRAGON,SILVER,STEEL,WOOD");
	private static final List<String> CRYSTAL_TYPES = values("D,C,B,A,S");
	private static final List<String> ACTION_TYPES = values("CALC,CALL_SKILL,CAPSULE,CREATE_MPCC,DICE,EQUIP,FISHINGSHOT,HARVEST,KEEP_EXP,NICK_COLOR,RECIPE,SEED,SHOW_ADVENTURER_GUIDE_BOOK,SHOW_HTML,SHOW_SSQ_STATUS,SKILL_MAINTAIN,SKILL_REDUCE,SOULSHOT,SPIRITSHOT,SUMMON_SOULSHOT,SUMMON_SPIRITSHOT,XMAS_OPEN");
	private static final List<String> WEAPON_TYPES = values("SWORD,BLUNT,DAGGER,POLE,DUALFIST,BOW,ETC,DUAL,FIST,FISHINGROD,FLAG");
	private static final List<String> ARMOR_TYPES = values("LIGHT,HEAVY,MAGIC");
	private static final List<String> ETC_ITEM_TYPES = values("ARROW,BLESS_SCRL_ENCHANT_AM,BLESS_SCRL_ENCHANT_WP,CASTLE_GUARD,COUPON,CROP,DYE,ELIXIR,HARVEST,LOTTO,LURE,MATERIAL,MATURECROP,PET_COLLAR,POTION,RACE_TICKET,RECIPE,RUNE,SCRL_ENCHANT_AM,SCRL_ENCHANT_WP,SCROLL,SEED,SEED2,TICKET_OF_LORD");
	private static final List<String> BODY_PARTS = values("alldress,back,chest,feet,gloves,hair,hairall,head,legs,lhand,lrhand,neck,onepiece,rear;lear,rfinger;lfinger,rhand,underwear");
	private static final List<String> ITEM_SKILL_TYPES = values("NORMAL,ON_ENCHANT_4,ON_UNEQUIP,ON_CRITICAL_SKILL,ON_MAGIC_SKILL");
	private static final Set<String> BOOLEAN_KEYS = Set.of("element_enabled", "enchant_enabled", "ex_immediate_effect", "for_npc", "immediate_effect", "isAttackWeapon", "isForceEquip", "is_depositable", "is_destroyable", "is_dropable", "is_magic_weapon", "is_oly_restricted", "is_premium", "is_questitem", "is_sellable", "is_stackable", "is_tradable", "useWeaponSkillsOnly");
	private static final Set<String> INTEGER_KEYS = Set.of("attack_range", "change_weaponId", "crystal_count", "displayId", "duration", "equip_reuse_delay", "mp_consume", "oncrit_chance", "onmagic_chance", "price", "random_damage", "recipe_id", "reuse_delay", "shared_reuse_group", "soulshots", "spiritshots", "time", "useSkillDisTime", "weight");
	private static final Set<String> EQUIPMENT_KEYS = Set.of("bodypart", "equip_reuse_delay", "duration", "time", "crystal_type", "crystal_count", "element_enabled", "enchant_enabled", "useSkillDisTime", "unequip_skill");
	private static final Set<String> TYPE_KEYS = Set.of("weapon_type", "armor_type", "etcitem_type", "handler", "is_magic_weapon", "soulshots", "spiritshots", "mp_consume", "attack_range", "damage_range", "random_damage", "reduced_soulshot", "reduced_mp_consume", "change_weaponId", "isForceEquip", "isAttackWeapon", "useWeaponSkillsOnly", "item_skill", "enchant4_skill", "oncrit_skill", "oncrit_chance", "onmagic_skill", "onmagic_chance");
	private static final Set<String> GENERAL_KEYS = Set.of("displayId", "name", "additionalName", "icon", "weight", "material", "price", "default_action", "commissionItemType");
	private static final Map<String, List<String>> ENUMS = createEnums();
	
	public String getRootAttribute(String xml, String name)
	{
		return safe(ItemXmlSpans.attribute(ItemXmlSpans.rootItem(xml).getOpeningTag(xml), name));
	}
	
	public String updateRootAttribute(String xml, String name, String value) throws Exception
	{
		final ItemXmlSpans.ElementSpan root = ItemXmlSpans.rootItem(xml);
		final String result = replace(xml, root.getStart(), root.getContentStart(), ItemXmlSpans.replaceAttribute(root.getOpeningTag(xml), name, value, false));
		NpcXmlUtil.parse(result);
		return result;
	}
	
	public List<ItemSetProperty> inspectSetProperties(String xml) throws Exception
	{
		final Element root = NpcXmlUtil.parse(xml).getDocumentElement();
		final List<ItemSetProperty> result = new ArrayList<>();
		for (Node node = root.getFirstChild(); node != null; node = node.getNextSibling())
		{
			if ((node.getNodeType() != Node.ELEMENT_NODE) || !"set".equals(node.getNodeName()))
			{
				continue;
			}
			
			final Element element = (Element) node;
			final String name = element.getAttribute("name");
			final String value = element.getAttribute("val");
			result.add(new ItemSetProperty(name, value, category(name), kind(name), options(name, value)));
		}
		
		return Collections.unmodifiableList(result);
	}
	
	public String updateSetProperty(String xml, ItemSetProperty property, String value) throws Exception
	{
		final String name = property.getName();
		for (ItemXmlSpans.ElementSpan span : ItemXmlSpans.directChildren(ItemXmlSpans.spans(xml), "item", "set"))
		{
			final String opening = span.getOpeningTag(xml);
			if (name.equals(ItemXmlSpans.attribute(opening, "name")))
			{
				final String result = replace(xml, span.getStart(), span.getContentStart(), ItemXmlSpans.replaceAttribute(opening, "val", value, false));
				NpcXmlUtil.parse(result);
				return result;
			}
		}
		
		throw new IllegalArgumentException("Could not locate item set '" + name + "'.");
	}
	
	public List<ItemStatRecord> inspectStats(String xml)
	{
		final List<ItemXmlSpans.ElementSpan> spans = ItemXmlSpans.spans(xml);
		final List<ItemStatRecord> result = new ArrayList<>();
		int ordinal = 0;
		for (ItemXmlSpans.ElementSpan parent : ItemXmlSpans.directChildren(spans, "item", "stats"))
		{
			for (ItemXmlSpans.ElementSpan span : ItemXmlSpans.childrenOfSpan(spans, parent, "stat"))
			{
				final String opening = span.getOpeningTag(xml);
				final String type = safe(ItemXmlSpans.attribute(opening, "type"));
				final String elementXml = span.getXml(xml);
				final int textEnd = elementXml.lastIndexOf("</");
				result.add(new ItemStatRecord(ordinal++, type, textEnd < 0 ? "" : elementXml.substring(opening.length(), textEnd).trim()));
			}
		}
		
		return Collections.unmodifiableList(result);
	}
	
	public String updateStat(String xml, ItemStatRecord record, String value) throws Exception
	{
		final List<ItemXmlSpans.ElementSpan> spans = ItemXmlSpans.spans(xml);
		final int row = record.getOrdinal();
		int ordinal = 0;
		for (ItemXmlSpans.ElementSpan parent : ItemXmlSpans.directChildren(spans, "item", "stats"))
		{
			for (ItemXmlSpans.ElementSpan span : ItemXmlSpans.childrenOfSpan(spans, parent, "stat"))
			{
				if (ordinal++ == row)
				{
					final String elementXml = span.getXml(xml);
					final int textEnd = elementXml.lastIndexOf("</");
					if (textEnd < 0)
					{
						throw new IllegalArgumentException("Stat row " + row + " is not a normal element.");
					}
					
					final String result = replace(xml, span.getStart(), span.getEnd(), span.getOpeningTag(xml) + ItemXmlSpans.escapeText(value) + elementXml.substring(textEnd));
					NpcXmlUtil.parse(result);
					return result;
				}
			}
		}
		
		throw new IllegalArgumentException("Could not locate stat row " + row + ".");
	}
	
	public List<ItemSkillRecord> inspectSkills(String xml) throws Exception
	{
		final List<ItemXmlSpans.ElementSpan> spans = ItemXmlSpans.spans(xml);
		final List<ItemSkillRecord> result = new ArrayList<>();
		int ordinal = 0;
		for (ItemXmlSpans.ElementSpan parent : ItemXmlSpans.directChildren(spans, "item", "skills"))
		{
			for (ItemXmlSpans.ElementSpan span : ItemXmlSpans.childrenOfSpan(spans, parent, "skill"))
			{
				final String opening = span.getOpeningTag(xml);
				final int id = intValue(ItemXmlSpans.attribute(opening, "id"));
				final int level = intValue(ItemXmlSpans.attribute(opening, "level"));
				final String type = safe(ItemXmlSpans.attribute(opening, "type"));
				final String chance = safe(ItemXmlSpans.attribute(opening, "type_chance"));
				result.add(new ItemSkillRecord("skills", ordinal++, id, level, type.isBlank() ? "NORMAL" : type, chance, ""));
			}
		}
		
		// C1 retains two historical item_skill set references. Preserve and edit them in-place.
		final Map<String, String> values = setMap(inspectSetProperties(xml));
		for (String propertyName : List.of("item_skill", "enchant4_skill", "oncrit_skill", "onmagic_skill", "unequip_skill"))
		{
			final String propertyValue = values.get(propertyName);
			if ((propertyValue == null) || propertyValue.isBlank())
			{
				continue;
			}
			
			final String chance = "oncrit_skill".equals(propertyName) ? safe(values.get("oncrit_chance")) : ("onmagic_skill".equals(propertyName) ? safe(values.get("onmagic_chance")) : "");
			final String[] references = propertyValue.split(";", -1);
			for (int legacyOrdinal = 0; legacyOrdinal < references.length; legacyOrdinal++)
			{
				final String reference = references[legacyOrdinal].trim();
				final int separator = reference.indexOf('-');
				result.add(new ItemSkillRecord(propertyName, legacyOrdinal, separator > 0 ? intValue(reference.substring(0, separator)) : 0, (separator > 0) && (separator < (reference.length() - 1)) ? intValue(reference.substring(separator + 1)) : 0, legacySkillType(propertyName), chance, ""));
			}
		}
		
		return Collections.unmodifiableList(result);
	}
	
	public String updateSkill(String xml, ItemSkillRecord record, String attribute, String value) throws Exception
	{
		if ((record == null) || (attribute == null))
		{
			throw new IllegalArgumentException("An item skill row and attribute are required.");
		}
		
		final String container = record.getContainer();
		if ("skills".equals(container))
		{
			if (!"id".equals(attribute) && !"level".equals(attribute) && !"type".equals(attribute) && !"type_chance".equals(attribute))
			{
				throw new IllegalArgumentException("Early Chronicle item skills support ID, level, type, and type_chance edits.");
			}
			
			final ItemXmlSpans.ElementSpan span = findNestedOrdinal(xml, "skills", "skill", record.getOrdinal());
			final boolean optional = "type".equals(attribute) || "type_chance".equals(attribute);
			final String storedValue = "type".equals(attribute) && "NORMAL".equals(value) ? "" : value;
			final String result = replace(xml, span.getStart(), span.getContentStart(), ItemXmlSpans.replaceAttribute(span.getOpeningTag(xml), attribute, storedValue, optional && ((storedValue == null) || storedValue.isBlank())));
			NpcXmlUtil.parse(result);
			return result;
		}
		
		// Legacy C1 set-based item_skill compatibility.
		if ("type_chance".equals(attribute))
		{
			final String chanceProperty;
			if ("oncrit_skill".equals(container))
			{
				chanceProperty = "oncrit_chance";
			}
			else if ("onmagic_skill".equals(container))
			{
				chanceProperty = "onmagic_chance";
			}
			else
			{
				throw new IllegalArgumentException("Chance is not available for this legacy item skill reference.");
			}
			
			for (ItemSetProperty property : inspectSetProperties(xml))
			{
				if (chanceProperty.equals(property.getName()))
				{
					return updateSetProperty(xml, property, value);
				}
			}
			
			throw new IllegalArgumentException("Could not locate companion set '" + chanceProperty + "'.");
		}
		
		if (!"id".equals(attribute) && !"level".equals(attribute))
		{
			throw new IllegalArgumentException("Legacy item skill rows only support ID, level, and applicable chance edits.");
		}
		
		final int row = record.getOrdinal();
		for (ItemSetProperty property : inspectSetProperties(xml))
		{
			if (!container.equals(property.getName()))
			{
				continue;
			}
			
			final String[] references = property.getValue().split(";", -1);
			if ((row < 0) || (row >= references.length))
			{
				throw new IllegalArgumentException("Could not locate legacy skill reference " + (row + 1) + ".");
			}
			
			final String reference = references[row].trim();
			final int separator = reference.indexOf('-');
			if ((separator <= 0) || (separator >= (reference.length() - 1)))
			{
				throw new IllegalArgumentException("Legacy skill reference must use skillId-level format.");
			}
			
			references[row] = ("id".equals(attribute) ? value : reference.substring(0, separator)) + "-" + ("level".equals(attribute) ? value : reference.substring(separator + 1));
			final StringBuilder updated = new StringBuilder();
			for (int index = 0; index < references.length; index++)
			{
				if (index > 0)
				{
					updated.append(';');
				}
				updated.append(references[index].trim());
			}
			
			return updateSetProperty(xml, property, updated.toString());
		}
		
		throw new IllegalArgumentException("Could not locate legacy item skill set '" + container + "'.");
	}
	
	public List<ItemCapsuleRecord> inspectCapsules(String xml)
	{
		final List<ItemXmlSpans.ElementSpan> spans = ItemXmlSpans.spans(xml);
		final List<ItemCapsuleRecord> result = new ArrayList<>();
		int ordinal = 0;
		for (ItemXmlSpans.ElementSpan parent : ItemXmlSpans.directChildren(spans, "item", "capsuled_items"))
		{
			for (ItemXmlSpans.ElementSpan span : ItemXmlSpans.childrenOfSpan(spans, parent, "item"))
			{
				final String opening = span.getOpeningTag(xml);
				result.add(new ItemCapsuleRecord(ordinal++, intValue(ItemXmlSpans.attribute(opening, "id")), safe(ItemXmlSpans.attribute(opening, "min")), safe(ItemXmlSpans.attribute(opening, "max")), safe(ItemXmlSpans.attribute(opening, "chance")), safe(ItemXmlSpans.attribute(opening, "minEnchant")), safe(ItemXmlSpans.attribute(opening, "maxEnchant"))));
			}
		}
		
		return Collections.unmodifiableList(result);
	}
	
	public String updateCapsule(String xml, ItemCapsuleRecord record, String attribute, String value) throws Exception
	{
		final ItemXmlSpans.ElementSpan span = findNestedOrdinal(xml, "capsuled_items", "item", record.getOrdinal());
		final String result = replace(xml, span.getStart(), span.getContentStart(), ItemXmlSpans.replaceAttribute(span.getOpeningTag(xml), attribute, value, ("minEnchant".equals(attribute) || "maxEnchant".equals(attribute)) && ((value == null) || value.isBlank())));
		NpcXmlUtil.parse(result);
		return result;
	}
	
	public List<ItemConditionRecord> inspectConditions(String xml)
	{
		final List<ItemConditionRecord> result = new ArrayList<>();
		int ordinal = 0;
		for (ItemXmlSpans.ElementSpan span : ItemXmlSpans.directChildren(ItemXmlSpans.spans(xml), "item", "conditions"))
		{
			result.add(new ItemConditionRecord(ordinal, "Conditions " + (ordinal + 1), span.getXml(xml)));
			ordinal++;
		}
		
		return Collections.unmodifiableList(result);
	}
	
	public String updateCondition(String xml, ItemConditionRecord record, String conditionXml) throws Exception
	{
		final Document wrapper = NpcXmlUtil.parse("<item>" + conditionXml + "</item>");
		int elements = 0;
		for (Node node = wrapper.getDocumentElement().getFirstChild(); node != null; node = node.getNextSibling())
		{
			if (node.getNodeType() == Node.ELEMENT_NODE)
			{
				elements++;
				if (!"conditions".equals(node.getNodeName()))
				{
					throw new IllegalArgumentException("Condition editor accepts exactly one <conditions> block.");
				}
			}
		}
		
		if (elements != 1)
		{
			throw new IllegalArgumentException("Condition editor accepts exactly one <conditions> block.");
		}
		
		final List<ItemXmlSpans.ElementSpan> conditions = ItemXmlSpans.directChildren(ItemXmlSpans.spans(xml), "item", "conditions");
		final int row = record.getOrdinal();
		if ((row < 0) || (row >= conditions.size()))
		{
			throw new IllegalArgumentException("Could not locate conditions block " + (row + 1) + ".");
		}
		
		final ItemXmlSpans.ElementSpan span = conditions.get(row);
		final String result = replace(xml, span.getStart(), span.getEnd(), conditionXml.trim());
		NpcXmlUtil.parse(result);
		return result;
	}
	
	public List<String> summarizeChanges(String originalXml, String currentXml, int maximum) throws Exception
	{
		if (originalXml.equals(currentXml))
		{
			return Collections.emptyList();
		}
		
		final List<String> result = new ArrayList<>();
		for (String attribute : List.of("name", "additionalName"))
		{
			addChange(result, attribute, getRootAttribute(originalXml, attribute), getRootAttribute(currentXml, attribute), maximum);
		}
		
		final Map<String, String> beforeSets = setMap(inspectSetProperties(originalXml));
		for (Map.Entry<String, String> entry : setMap(inspectSetProperties(currentXml)).entrySet())
		{
			final String key = entry.getKey();
			addChange(result, key, beforeSets.get(key), entry.getValue(), maximum);
			if (result.size() >= maximum)
			{
				return Collections.unmodifiableList(result);
			}
		}
		
		addIndexedChanges(result, "stat", statValues(inspectStats(originalXml)), statValues(inspectStats(currentXml)), maximum);
		addIndexedChanges(result, "skill", skillValues(inspectSkills(originalXml)), skillValues(inspectSkills(currentXml)), maximum);
		addIndexedChanges(result, "capsule", capsuleValues(inspectCapsules(originalXml)), capsuleValues(inspectCapsules(currentXml)), maximum);
		if ((result.size() < maximum) && !conditionValues(inspectConditions(originalXml)).equals(conditionValues(inspectConditions(currentXml))))
		{
			result.add("conditions: modified");
		}
		
		if (result.isEmpty())
		{
			result.add("Raw XML changed");
		}
		
		return Collections.unmodifiableList(result);
	}
	
	public static List<String> itemSkillTypes()
	{
		return ITEM_SKILL_TYPES;
	}
	
	public static List<String> enumOptions(String name)
	{
		return ENUMS.getOrDefault(name, Collections.emptyList());
	}
	
	private static Category category(String name)
	{
		if (BOOLEAN_KEYS.contains(name))
		{
			return Category.FLAGS;
		}
		
		if (TYPE_KEYS.contains(name))
		{
			return Category.TYPE_SPECIFIC;
		}
		
		if (EQUIPMENT_KEYS.contains(name))
		{
			return Category.EQUIPMENT;
		}
		
		if (GENERAL_KEYS.contains(name))
		{
			return Category.GENERAL;
		}
		
		return Category.OTHER;
	}
	
	private static Kind kind(String name)
	{
		if (BOOLEAN_KEYS.contains(name))
		{
			return Kind.BOOLEAN;
		}
		
		if (ENUMS.containsKey(name))
		{
			return Kind.ENUM;
		}
		
		if ("damage_range".equals(name))
		{
			return Kind.DAMAGE_RANGE;
		}
		
		if ("reduced_soulshot".equals(name) || "reduced_mp_consume".equals(name))
		{
			return Kind.INTEGER_PAIR;
		}
		
		if (INTEGER_KEYS.contains(name))
		{
			return Kind.INTEGER;
		}
		
		return Kind.TEXT;
	}
	
	private static List<String> options(String name, String current)
	{
		final List<String> source = ENUMS.get(name);
		if (source == null)
		{
			return Collections.emptyList();
		}
		
		if ((current == null) || current.isBlank() || source.contains(current))
		{
			return source;
		}
		
		final List<String> result = new ArrayList<>(source.size() + 1);
		result.add(current);
		result.addAll(source);
		return Collections.unmodifiableList(result);
	}
	
	private static String legacySkillType(String propertyName)
	{
		if ("enchant4_skill".equals(propertyName))
		{
			return "ON_ENCHANT";
		}
		
		if ("oncrit_skill".equals(propertyName))
		{
			return "ON_CRITICAL_SKILL";
		}
		
		if ("onmagic_skill".equals(propertyName))
		{
			return "ON_MAGIC_SKILL";
		}
		
		if ("unequip_skill".equals(propertyName))
		{
			return "ON_UNEQUIP";
		}
		
		return "NORMAL";
	}
	
	private static Map<String, List<String>> createEnums()
	{
		final Map<String, List<String>> result = new HashMap<>();
		result.put("material", MATERIAL_TYPES);
		result.put("crystal_type", CRYSTAL_TYPES);
		result.put("default_action", ACTION_TYPES);
		result.put("weapon_type", WEAPON_TYPES);
		result.put("armor_type", ARMOR_TYPES);
		result.put("etcitem_type", ETC_ITEM_TYPES);
		result.put("bodypart", BODY_PARTS);
		return Collections.unmodifiableMap(result);
	}
	
	private static ItemXmlSpans.ElementSpan findNestedOrdinal(String xml, String parentName, String childName, int ordinal)
	{
		final List<ItemXmlSpans.ElementSpan> spans = ItemXmlSpans.spans(xml);
		int index = 0;
		for (ItemXmlSpans.ElementSpan parent : ItemXmlSpans.directChildren(spans, "item", parentName))
		{
			for (ItemXmlSpans.ElementSpan span : ItemXmlSpans.childrenOfSpan(spans, parent, childName))
			{
				if (index++ == ordinal)
				{
					return span;
				}
			}
		}
		
		throw new IllegalArgumentException("Could not locate " + parentName + "/" + childName + " row " + ordinal + ".");
	}
	
	private static String replace(String source, int start, int end, String value)
	{
		return source.substring(0, start) + value + source.substring(end);
	}
	
	private static int intValue(String value)
	{
		try
		{
			return Integer.parseInt(safe(value));
		}
		catch (NumberFormatException e)
		{
			return 0;
		}
	}
	
	private static void addChange(List<String> result, String name, String before, String after, int maximum)
	{
		if ((result.size() < maximum) && !safe(before).equals(safe(after)))
		{
			result.add(name + ": " + display(before) + " -> " + display(after));
		}
	}
	
	private static void addIndexedChanges(List<String> result, String label, List<String> before, List<String> after, int maximum)
	{
		final int count = Math.max(before.size(), after.size());
		for (int index = 0; (index < count) && (result.size() < maximum); index++)
		{
			final String left = index < before.size() ? before.get(index) : "";
			final String right = index < after.size() ? after.get(index) : "";
			if (!left.equals(right))
			{
				result.add(label + "[" + (index + 1) + "]: " + display(left) + " -> " + display(right));
			}
		}
	}
	
	private static Map<String, String> setMap(List<ItemSetProperty> properties)
	{
		final Map<String, String> result = new LinkedHashMap<>();
		for (ItemSetProperty property : properties)
		{
			result.put(property.getName(), property.getValue());
		}
		
		return result;
	}
	
	private static List<String> statValues(List<ItemStatRecord> records)
	{
		final List<String> result = new ArrayList<>();
		for (ItemStatRecord record : records)
		{
			result.add(record.getType() + "=" + record.getValue());
		}
		
		return result;
	}
	
	private static List<String> skillValues(List<ItemSkillRecord> records)
	{
		final List<String> result = new ArrayList<>();
		for (ItemSkillRecord record : records)
		{
			result.add(record.getContainer() + ":" + record.getId() + ":" + record.getLevel() + ":" + record.getType() + ":" + record.getChance() + ":" + record.getValue());
		}
		
		return result;
	}
	
	private static List<String> capsuleValues(List<ItemCapsuleRecord> records)
	{
		final List<String> result = new ArrayList<>();
		for (ItemCapsuleRecord record : records)
		{
			result.add(record.getItemId() + ":" + record.getMin() + ":" + record.getMax() + ":" + record.getChance() + ":" + record.getMinEnchant() + ":" + record.getMaxEnchant());
		}
		
		return result;
	}
	
	private static List<String> conditionValues(List<ItemConditionRecord> records)
	{
		final List<String> result = new ArrayList<>();
		for (ItemConditionRecord record : records)
		{
			result.add(record.getXml());
		}
		
		return result;
	}
	
	private static String display(String value)
	{
		final String safe = safe(value);
		return safe.isBlank() ? "<empty>" : safe;
	}
	
	private static String safe(String value)
	{
		return value == null ? "" : value;
	}
	
	private static List<String> values(String csv)
	{
		return Collections.unmodifiableList(Arrays.asList(csv.split(",")));
	}
}
