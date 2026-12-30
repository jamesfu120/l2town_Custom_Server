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
package org.l2jmobius.gameserver.entity.actor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.time.TimeUtil;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.LoginServerThread;
import org.l2jmobius.gameserver.ai.CreatureAI;
import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.ai.PlayerAI;
import org.l2jmobius.gameserver.ai.SummonAI;
import org.l2jmobius.gameserver.cache.RelationCache;
import org.l2jmobius.gameserver.communitybbs.BB.Forum;
import org.l2jmobius.gameserver.communitybbs.Manager.ForumsBBSManager;
import org.l2jmobius.gameserver.config.FeatureConfig;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.PvpConfig;
import org.l2jmobius.gameserver.config.RatesConfig;
import org.l2jmobius.gameserver.config.custom.AutoPlayConfig;
import org.l2jmobius.gameserver.config.custom.FactionSystemConfig;
import org.l2jmobius.gameserver.config.custom.FakePlayersConfig;
import org.l2jmobius.gameserver.config.custom.FreeMountsConfig;
import org.l2jmobius.gameserver.config.custom.MultilingualSupportConfig;
import org.l2jmobius.gameserver.config.custom.OfflinePlayConfig;
import org.l2jmobius.gameserver.config.custom.OfflineTradeConfig;
import org.l2jmobius.gameserver.config.custom.PremiumSystemConfig;
import org.l2jmobius.gameserver.config.custom.PrivateStoreRangeConfig;
import org.l2jmobius.gameserver.config.custom.PvpAnnounceConfig;
import org.l2jmobius.gameserver.config.custom.PvpRewardItemConfig;
import org.l2jmobius.gameserver.config.custom.PvpTitleColorConfig;
import org.l2jmobius.gameserver.config.custom.RebirthConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.holders.AccessLevel;
import org.l2jmobius.gameserver.data.holders.PetLevelData;
import org.l2jmobius.gameserver.data.holders.SellBuffHolder;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.data.sql.OfflinePlayTable;
import org.l2jmobius.gameserver.data.sql.OfflineTraderTable;
import org.l2jmobius.gameserver.data.sql.PlayerInfoTable;
import org.l2jmobius.gameserver.data.sql.SummonEffectTable;
import org.l2jmobius.gameserver.data.sql.SummonInfoTable;
import org.l2jmobius.gameserver.data.xml.AdminData;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.data.xml.ClassListData;
import org.l2jmobius.gameserver.data.xml.EnchantSkillGroupsData;
import org.l2jmobius.gameserver.data.xml.ExperienceData;
import org.l2jmobius.gameserver.data.xml.ExperienceLossData;
import org.l2jmobius.gameserver.data.xml.FishData;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.data.xml.NpcNameLocalisationData;
import org.l2jmobius.gameserver.data.xml.PetData;
import org.l2jmobius.gameserver.data.xml.PlayerTemplateData;
import org.l2jmobius.gameserver.data.xml.SendMessageLocalisationData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.appearance.PlayerAppearance;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Team;
import org.l2jmobius.gameserver.entity.actor.enums.player.GroupType;
import org.l2jmobius.gameserver.entity.actor.enums.player.IllegalActionPunishmentType;
import org.l2jmobius.gameserver.entity.actor.enums.player.MountType;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerAction;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.enums.player.PrivateStoreType;
import org.l2jmobius.gameserver.entity.actor.enums.player.Sex;
import org.l2jmobius.gameserver.entity.actor.enums.player.ShortcutType;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.actor.holders.creature.TimeStamp;
import org.l2jmobius.gameserver.entity.actor.holders.player.ArenaParticipantsHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.AutoPlaySettingsHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.AutoUseSettingsHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.BlockList;
import org.l2jmobius.gameserver.entity.actor.holders.player.ContactList;
import org.l2jmobius.gameserver.entity.actor.holders.player.CubicList;
import org.l2jmobius.gameserver.entity.actor.holders.player.DeathPenalty;
import org.l2jmobius.gameserver.entity.actor.holders.player.Duel;
import org.l2jmobius.gameserver.entity.actor.holders.player.Friends;
import org.l2jmobius.gameserver.entity.actor.holders.player.HennaList;
import org.l2jmobius.gameserver.entity.actor.holders.player.Macro;
import org.l2jmobius.gameserver.entity.actor.holders.player.MacroList;
import org.l2jmobius.gameserver.entity.actor.holders.player.MovieHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.Nevit;
import org.l2jmobius.gameserver.entity.actor.holders.player.ObserverMode;
import org.l2jmobius.gameserver.entity.actor.holders.player.OfflineMode;
import org.l2jmobius.gameserver.entity.actor.holders.player.PremiumItemList;
import org.l2jmobius.gameserver.entity.actor.holders.player.Radar;
import org.l2jmobius.gameserver.entity.actor.holders.player.RecipeBook;
import org.l2jmobius.gameserver.entity.actor.holders.player.Recommendations;
import org.l2jmobius.gameserver.entity.actor.holders.player.Shortcut;
import org.l2jmobius.gameserver.entity.actor.holders.player.Shortcuts;
import org.l2jmobius.gameserver.entity.actor.holders.player.SubClassHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.TeleportBookmarkList;
import org.l2jmobius.gameserver.entity.actor.instance.AirShip;
import org.l2jmobius.gameserver.entity.actor.instance.Boat;
import org.l2jmobius.gameserver.entity.actor.instance.ControlTower;
import org.l2jmobius.gameserver.entity.actor.instance.Cubic;
import org.l2jmobius.gameserver.entity.actor.instance.Decoy;
import org.l2jmobius.gameserver.entity.actor.instance.Defender;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.actor.instance.EventMonster;
import org.l2jmobius.gameserver.entity.actor.instance.FriendlyMob;
import org.l2jmobius.gameserver.entity.actor.instance.Guard;
import org.l2jmobius.gameserver.entity.actor.instance.TamedBeast;
import org.l2jmobius.gameserver.entity.actor.instance.Trap;
import org.l2jmobius.gameserver.entity.actor.stat.PlayerStat;
import org.l2jmobius.gameserver.entity.actor.status.PlayerStatus;
import org.l2jmobius.gameserver.entity.actor.tasks.player.DismountTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.FameTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.InventoryEnableTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.LookingForFishTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.PetFeedTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.RecoBonusTaskEnd;
import org.l2jmobius.gameserver.entity.actor.tasks.player.RentPetTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.ResetChargesTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.ResetSoulsTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.SitDownTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.StandUpTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.TeleportWatchdogTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.VitalityTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.WarnUserTakeBreakTask;
import org.l2jmobius.gameserver.entity.actor.tasks.player.WaterTask;
import org.l2jmobius.gameserver.entity.actor.templates.PlayerTemplate;
import org.l2jmobius.gameserver.entity.actor.transform.AdditionalSkillHolder;
import org.l2jmobius.gameserver.entity.actor.transform.Transform;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanAccess;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.entity.clan.ClanPrivileges;
import org.l2jmobius.gameserver.entity.groups.CommandChannel;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.groups.PartyDistributionType;
import org.l2jmobius.gameserver.entity.groups.PartyMessageType;
import org.l2jmobius.gameserver.entity.groups.matching.PartyMatchRoom;
import org.l2jmobius.gameserver.entity.groups.matching.PartyMatchRoomList;
import org.l2jmobius.gameserver.entity.groups.matching.PartyMatchWaitingList;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.Armor;
import org.l2jmobius.gameserver.entity.item.EtcItem;
import org.l2jmobius.gameserver.entity.item.Henna;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.Weapon;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.enums.ItemLocation;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.enums.ShotType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.ActionType;
import org.l2jmobius.gameserver.entity.item.type.ArmorType;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.ItemType;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.itemcontainer.ItemContainer;
import org.l2jmobius.gameserver.entity.itemcontainer.PetInventory;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerFreight;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerInventory;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerRefund;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerWarehouse;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.entity.zone.ZoneRegion;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.entity.zone.type.BossZone;
import org.l2jmobius.gameserver.entity.zone.type.FishingZone;
import org.l2jmobius.gameserver.entity.zone.type.WaterZone;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.handler.IItemHandler;
import org.l2jmobius.gameserver.handler.ItemHandler;
import org.l2jmobius.gameserver.interfaces.ILocational;
import org.l2jmobius.gameserver.managers.AntiFeedManager;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.CoupleManager;
import org.l2jmobius.gameserver.managers.CursedWeaponsManager;
import org.l2jmobius.gameserver.managers.DimensionalRiftManager;
import org.l2jmobius.gameserver.managers.DuelManager;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.managers.FortSiegeManager;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.HandysBlockCheckerManager;
import org.l2jmobius.gameserver.managers.IdManager;
import org.l2jmobius.gameserver.managers.ItemManager;
import org.l2jmobius.gameserver.managers.ItemsOnGroundManager;
import org.l2jmobius.gameserver.managers.PunishmentManager;
import org.l2jmobius.gameserver.managers.RebirthManager;
import org.l2jmobius.gameserver.managers.RecipeManager;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.managers.SiegeManager;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.managers.games.AerialCleftManager;
import org.l2jmobius.gameserver.mechanics.effects.EffectFlag;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.playable.OnPlayableExpChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerFameChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemEquip;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerKarmaChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogout;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPKChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerProfessionCancel;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerProfessionChange;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPvPChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPvPKill;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerSit;
import org.l2jmobius.gameserver.mechanics.events.listeners.FunctionEventListener;
import org.l2jmobius.gameserver.mechanics.events.returns.TerminateReturn;
import org.l2jmobius.gameserver.mechanics.fishing.Fish;
import org.l2jmobius.gameserver.mechanics.fishing.Fishing;
import org.l2jmobius.gameserver.mechanics.krateisCube.KrateiArena;
import org.l2jmobius.gameserver.mechanics.multisell.PreparedListContainer;
import org.l2jmobius.gameserver.mechanics.olympiad.Hero;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameManager;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameTask;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadManager;
import org.l2jmobius.gameserver.mechanics.punishment.PunishmentAffect;
import org.l2jmobius.gameserver.mechanics.punishment.PunishmentType;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.ScriptTimer;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSigns;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSignsFestival;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.mechanics.siege.Siege;
import org.l2jmobius.gameserver.mechanics.siege.TerritoryWard;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.CommonSkill;
import org.l2jmobius.gameserver.mechanics.skill.MountEnabledSkillList;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.SkillCastingType;
import org.l2jmobius.gameserver.mechanics.skill.enums.FlyType;
import org.l2jmobius.gameserver.mechanics.skill.enums.NextActionType;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillLearn;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillUseHolder;
import org.l2jmobius.gameserver.mechanics.skill.targets.AffectScope;
import org.l2jmobius.gameserver.mechanics.skill.targets.TargetType;
import org.l2jmobius.gameserver.mechanics.stats.Formulas;
import org.l2jmobius.gameserver.mechanics.stats.MoveType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.mechanics.undergroundColiseum.UCTeam;
import org.l2jmobius.gameserver.mechanics.variables.AccountVariables;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.Disconnection;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.HtmlActionScope;
import org.l2jmobius.gameserver.network.holders.ClientHardwareInfoHolder;
import org.l2jmobius.gameserver.network.holders.RequestPartner;
import org.l2jmobius.gameserver.network.holders.TradeList;
import org.l2jmobius.gameserver.network.serverpackets.AbstractHtmlPacket;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.ChairSit;
import org.l2jmobius.gameserver.network.serverpackets.ChangeWaitType;
import org.l2jmobius.gameserver.network.serverpackets.CharInfo;
import org.l2jmobius.gameserver.network.serverpackets.ConfirmDlg;
import org.l2jmobius.gameserver.network.serverpackets.CreatureSay;
import org.l2jmobius.gameserver.network.serverpackets.EtcStatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.ExAutoSoulShot;
import org.l2jmobius.gameserver.network.serverpackets.ExBrExtraUserInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExDuelUpdateUserInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExFishingEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExFishingStart;
import org.l2jmobius.gameserver.network.serverpackets.ExGetBookMarkInfoPacket;
import org.l2jmobius.gameserver.network.serverpackets.ExGetOnAirShip;
import org.l2jmobius.gameserver.network.serverpackets.ExPrivateStoreSetWholeMsg;
import org.l2jmobius.gameserver.network.serverpackets.ExSetCompassZoneCode;
import org.l2jmobius.gameserver.network.serverpackets.ExStartScenePlayer;
import org.l2jmobius.gameserver.network.serverpackets.ExStorageMaxCount;
import org.l2jmobius.gameserver.network.serverpackets.ExVoteSystemInfo;
import org.l2jmobius.gameserver.network.serverpackets.GetOnVehicle;
import org.l2jmobius.gameserver.network.serverpackets.HennaInfo;
import org.l2jmobius.gameserver.network.serverpackets.InventoryUpdate;
import org.l2jmobius.gameserver.network.serverpackets.ItemList;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.network.serverpackets.MyTargetSelected;
import org.l2jmobius.gameserver.network.serverpackets.NicknameChanged;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PetInventoryUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListDelete;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreListBuy;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreListSell;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreManageListBuy;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreManageListSell;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreMsgBuy;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreMsgSell;
import org.l2jmobius.gameserver.network.serverpackets.RecipeShopMsg;
import org.l2jmobius.gameserver.network.serverpackets.RecipeShopSellList;
import org.l2jmobius.gameserver.network.serverpackets.RelationChanged;
import org.l2jmobius.gameserver.network.serverpackets.Ride;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SetupGauge;
import org.l2jmobius.gameserver.network.serverpackets.ShortcutInit;
import org.l2jmobius.gameserver.network.serverpackets.SkillCoolTime;
import org.l2jmobius.gameserver.network.serverpackets.SkillList;
import org.l2jmobius.gameserver.network.serverpackets.Snoop;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.network.serverpackets.StatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.StopMove;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.TargetSelected;
import org.l2jmobius.gameserver.network.serverpackets.TargetUnselected;
import org.l2jmobius.gameserver.network.serverpackets.TradeDone;
import org.l2jmobius.gameserver.network.serverpackets.TradeOtherDone;
import org.l2jmobius.gameserver.network.serverpackets.TradeStart;
import org.l2jmobius.gameserver.network.serverpackets.UserInfo;
import org.l2jmobius.gameserver.network.serverpackets.ValidateLocation;
import org.l2jmobius.gameserver.taskmanagers.AttackStanceTaskManager;
import org.l2jmobius.gameserver.taskmanagers.AutoPlayTaskManager;
import org.l2jmobius.gameserver.taskmanagers.AutoUseTaskManager;
import org.l2jmobius.gameserver.taskmanagers.DecayTaskManager;
import org.l2jmobius.gameserver.taskmanagers.GameTimeTaskManager;
import org.l2jmobius.gameserver.taskmanagers.ItemsAutoDestroyTaskManager;
import org.l2jmobius.gameserver.taskmanagers.PlayerAutoSaveTaskManager;
import org.l2jmobius.gameserver.taskmanagers.PvpFlagTaskManager;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * This class represents all player characters in the world.<br>
 * There is always a client-thread connected to this (except if a player-store is activated upon logout).
 */
public class Player extends Playable
{
	// Character Skill SQL String Definitions:
	private static final String RESTORE_SKILLS_FOR_CHAR = "SELECT skill_id,skill_level,skill_sub_level FROM character_skills WHERE charId=? AND class_index=?";
	private static final String UPDATE_CHARACTER_SKILL_LEVEL = "UPDATE character_skills SET skill_level=?, skill_sub_level=?  WHERE skill_id=? AND charId=? AND class_index=?";
	private static final String ADD_NEW_SKILLS = "REPLACE INTO character_skills (charId,skill_id,skill_level,skill_sub_level,class_index) VALUES (?,?,?,?,?)";
	private static final String DELETE_SKILL_FROM_CHAR = "DELETE FROM character_skills WHERE skill_id=? AND charId=? AND class_index=?";
	private static final String DELETE_CHAR_SKILLS = "DELETE FROM character_skills WHERE charId=? AND class_index=?";
	
	// Character Skill Save SQL String Definitions:
	private static final String ADD_SKILL_SAVE = "REPLACE INTO character_skills_save (charId,skill_id,skill_level,skill_sub_level,remaining_time,reuse_delay,systime,restore_type,class_index,buff_index) VALUES (?,?,?,?,?,?,?,?,?,?)";
	private static final String RESTORE_SKILL_SAVE = "SELECT skill_id,skill_level,skill_sub_level,remaining_time, reuse_delay, systime, restore_type FROM character_skills_save WHERE charId=? AND class_index=? ORDER BY buff_index ASC";
	private static final String DELETE_SKILL_SAVE = "DELETE FROM character_skills_save WHERE charId=? AND class_index=?";
	
	// Character Item Reuse Time String Definition:
	private static final String ADD_ITEM_REUSE_SAVE = "INSERT INTO character_item_reuse_save (charId,itemId,itemObjId,reuseDelay,systime) VALUES (?,?,?,?,?)";
	private static final String RESTORE_ITEM_REUSE_SAVE = "SELECT charId,itemId,itemObjId,reuseDelay,systime FROM character_item_reuse_save WHERE charId=?";
	private static final String DELETE_ITEM_REUSE_SAVE = "DELETE FROM character_item_reuse_save WHERE charId=?";
	
	// Character Character SQL String Definitions:
	private static final String INSERT_CHARACTER = "INSERT INTO characters (account_name,charId,char_name,level,maxHp,curHp,maxCp,curCp,maxMp,curMp,face,hairStyle,hairColor,sex,exp,sp,karma,fame,pvpkills,pkkills,clanid,race,classid,deletetime,cancraft,title,title_color,accesslevel,online,isin7sdungeon,clan_privs,wantspeace,base_class,newbie,nobless,power_grade,createDate,lastAccess) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
	private static final String UPDATE_CHARACTER = "UPDATE characters SET level=?,maxHp=?,curHp=?,maxCp=?,curCp=?,maxMp=?,curMp=?,face=?,hairStyle=?,hairColor=?,sex=?,heading=?,x=?,y=?,z=?,exp=?,expBeforeDeath=?,sp=?,karma=?,fame=?,pvpkills=?,pkkills=?,clanid=?,race=?,classid=?,deletetime=?,title=?,title_color=?,accesslevel=?,online=?,isin7sdungeon=?,clan_privs=?,wantspeace=?,base_class=?,onlinetime=?,newbie=?,nobless=?,power_grade=?,subpledge=?,lvl_joined_academy=?,apprentice=?,sponsor=?,clan_join_expiry_time=?,clan_create_expiry_time=?,char_name=?,death_penalty_level=?,bookmarkslot=?,vitality_points=?,language=?,faction=?,pccafe_points=? WHERE charId=?";
	private static final String RESTORE_CHARACTER = "SELECT * FROM characters WHERE charId=?";
	
	// Character Subclass SQL String Definitions:
	private static final String RESTORE_CHAR_SUBCLASSES = "SELECT class_id,exp,sp,level,class_index FROM character_subclasses WHERE charId=? ORDER BY class_index ASC";
	private static final String ADD_CHAR_SUBCLASS = "INSERT INTO character_subclasses (charId,class_id,exp,sp,level,class_index) VALUES (?,?,?,?,?,?)";
	private static final String UPDATE_CHAR_SUBCLASS = "UPDATE character_subclasses SET exp=?,sp=?,level=?,class_id=? WHERE charId=? AND class_index =?";
	private static final String DELETE_CHAR_SUBCLASS = "DELETE FROM character_subclasses WHERE charId=? AND class_index=?";
	
	// Character Henna SQL String Definitions:
	private static final String DELETE_CHAR_HENNA = "DELETE FROM character_hennas WHERE charId=? AND slot=? AND class_index=?";
	
	// Character Shortcut SQL String Definitions:
	private static final String DELETE_CHAR_SHORTCUTS = "DELETE FROM character_shortcuts WHERE charId=? AND class_index=?";
	
	public static final String NEWBIE_KEY = "NEWBIE";
	
	public static final int ID_NONE = -1;
	
	public static final int REQUEST_TIMEOUT = 15;
	
	private int _pcCafePoints = 0;
	
	private static final int[][] NEVIT_HOURGLASS_BONUS =
	{
		// @formatter:off
		{25, 50, 50, 50, 50, 50, 50, 50, 50, 50},
		{16, 33, 50, 50, 50, 50, 50, 50, 50, 50},
		{12, 25, 37, 50, 50, 50, 50, 50, 50, 50},
		{10, 20, 30, 40, 50, 50, 50, 50, 50, 50},
		{8, 16, 25, 33, 41, 50, 50, 50, 50, 50},
		{7, 14, 21, 28, 35, 42, 50, 50, 50, 50},
		{6, 12, 18, 25, 31, 37, 43, 50, 50, 50},
		{5, 11, 16, 22, 27, 33, 38, 44, 50, 50},
		{5, 10, 15, 20, 25, 30, 35, 40, 45, 50},
		// @formatter:on
	};
	
	private static final int NEVIT_HOURGLASS_ACTIVE = 0;
	private static final int NEVIT_HOURGLASS_PAUSED = 1;
	private static final int NEVIT_HOURGLASS_MAINTAIN = 10;
	
	private GameClient _client;
	private String _ip = "N/A";
	
	private final String _accountName;
	private long _deleteTimer;
	private Calendar _createDate = Calendar.getInstance();
	
	private String _lang = null;
	private String _htmlPrefix = "";
	
	private volatile boolean _isOnline = false;
	private final OfflineMode _offlineMode = new OfflineMode(this);
	private boolean _enteredWorld = false;
	private long _onlineTime;
	private long _onlineBeginTime;
	private long _lastAccess;
	private long _uptime;
	
	private final InventoryUpdate _inventoryUpdate = new InventoryUpdate();
	private ScheduledFuture<?> _inventoryUpdateTask;
	private ScheduledFuture<?> _itemListTask;
	private ScheduledFuture<?> _skillListTask;
	private ScheduledFuture<?> _updateAndBroadcastStatusTask;
	private ScheduledFuture<?> _broadcastCharInfoTask;
	private ScheduledFuture<?> _broadcastStatusUpdateTask;
	
	private boolean _subclassLock = false;
	protected int _baseClass;
	protected int _activeClass;
	protected int _classIndex = 0;
	
	/** Data for mounted pets. */
	private int _controlItemId;
	private PetLevelData _leveldata;
	private int _curFeed;
	protected Future<?> _mountFeedTask;
	private ScheduledFuture<?> _dismountTask;
	private boolean _petItems = false;
	
	/** The list of sub-classes this character has. */
	private final Map<Integer, SubClassHolder> _subClasses = new ConcurrentHashMap<>();
	
	private final PlayerAppearance _appearance;
	
	/** The Experience of the Player before the last Death Penalty */
	private long _expBeforeDeath;
	private final Object _expSpLock = new Object();
	
	/** The number of player killed during a PvP (the player killed was PvP Flagged) */
	private int _pvpKills;
	
	/** The PK counter of the Player (= Number of non PvP Flagged player killed) */
	private int _pkKills;
	
	/** The PvP Flag state of the Player (0=White, 1=Purple) */
	private byte _pvpFlag;
	
	/** The Fame of this Player */
	private int _fame;
	private ScheduledFuture<?> _fameTask;
	
	/** Vitality recovery task */
	private ScheduledFuture<?> _vitalityTask;
	
	private ScheduledFuture<?> _teleportWatchdog;
	
	/** The Siege state of the Player */
	private byte _siegeState = 0;
	
	/** The id of castle/fort which the Player is registered for siege */
	private int _siegeSide = 0;
	
	private int _curWeightPenalty = 0;
	
	private int _lastCompassZone; // The last compass zone update send to the client.
	
	private boolean _isIn7sDungeon = false;
	
	private final ContactList _contactList = new ContactList(this);
	
	private int _bookmarkSlot = 0; // The Teleport Bookmark Slot
	
	private final TeleportBookmarkList _teleportBookmarks = new TeleportBookmarkList(this);
	
	private boolean _canFeed;
	private boolean _isInSiege;
	private boolean _isInHideoutSiege = false;
	
	/** Olympiad */
	private boolean _inOlympiadMode = false;
	private boolean _olympiadStart = false;
	private int _olympiadGameId = -1;
	private int _olympiadSide = -1;
	/** Olympiad buff count. */
	private int _olyBuffsCount = 0;
	
	/** Duel */
	private boolean _isInDuel = false;
	private boolean _startingDuel = false;
	private int _duelState = Duel.DUELSTATE_NODUEL;
	private int _duelId = 0;
	private SystemMessageId _noDuelReason = SystemMessageId.THERE_IS_NO_OPPONENT_TO_RECEIVE_YOUR_CHALLENGE_FOR_A_DUEL;
	
	/** Boat and AirShip */
	private Vehicle _vehicle = null;
	private Location _inVehiclePosition;
	
	public ScheduledFuture<?> _taskForFish;
	private MountType _mountType = MountType.NONE;
	private int _mountNpcId;
	private int _mountLevel;
	/** Store object used to summon the strider you are mounting **/
	private int _mountObjectID = 0;
	
	public int _telemode = 0;
	
	private boolean _inCrystallize;
	private boolean _isCrafting;
	
	private final Map<Integer, Skill> _transformSkills = new ConcurrentHashMap<>();
	
	/** The recipe book and manufacture shop of the Player */
	private final RecipeBook _recipeBook = new RecipeBook(this);
	
	private final PremiumItemList _premiumItemList = new PremiumItemList(this);
	
	/** True if the Player is sitting */
	private boolean _waitTypeSitting;
	private boolean _sittingInProgress;
	private int _throneId;
	
	/** Location before entering Observer Mode */
	private final Location _lastLoc = new Location(0, 0, 0);
	private final ObserverMode _observerMode = new ObserverMode(this);
	private boolean _freeLook = false;
	
	/** Stored from last ValidatePosition **/
	private final Location _lastServerPosition = new Location(0, 0, 0);
	
	private final AtomicBoolean _blinkActive = new AtomicBoolean();
	
	private final Recommendations _recommendations = new Recommendations(this);
	/** Recommendation Bonus task **/
	private ScheduledFuture<?> _nevitHourglassTask;
	
	private final PlayerInventory _inventory = new PlayerInventory(this);
	private final PlayerFreight _freight = new PlayerFreight(this);
	private final PlayerWarehouse _warehouse = new PlayerWarehouse(this);
	private PlayerRefund _refund;
	
	private PrivateStoreType _privateStoreType = PrivateStoreType.NONE;
	
	private TradeList _activeTradeList;
	private ItemContainer _activeWarehouse;
	private String _storeName = "";
	private TradeList _sellList;
	private TradeList _buyList;
	
	// Multisell
	private PreparedListContainer _currentMultiSell = null;
	
	/** Bitmask used to keep track of one-time/newbie quest rewards */
	private int _newbie;
	
	private boolean _noble = false;
	private boolean _hero = false;
	
	/** Premium System */
	private boolean _premiumStatus = false;
	
	/** Faction System */
	private boolean _isGood = false;
	private boolean _isEvil = false;
	
	/** The Npc corresponding to the last Folk which one the player talked. */
	private Npc _lastFolkNpc = null;
	
	/** Last NPC Id talked on a quest */
	private int _questNpcObject = 0;
	
	/** The table containing all Quests began by the Player */
	private final Map<String, QuestState> _quests = new ConcurrentSkipListMap<>(String.CASE_INSENSITIVE_ORDER);
	
	/** The list containing all shortcuts of this player. */
	private final Shortcuts _shortcuts = new Shortcuts(this);
	
	/** The list containing all macros of this player. */
	private final MacroList _macros = new MacroList(this);
	
	private final Set<Player> _snoopListener = ConcurrentHashMap.newKeySet(1);
	private final Set<Player> _snoopedPlayer = ConcurrentHashMap.newKeySet(1);
	
	private final HennaList _hennas = new HennaList(this);
	
	/** The Summon of the Player */
	private Summon _summon = null;
	/** The Decoy of the Player */
	private Decoy _decoy = null;
	/** The Trap of the Player */
	private Trap _trap = null;
	/** The Agathion of the Player */
	private int _agathionId = 0;
	
	// Apparently, a Player CAN have both a summon AND a tamed beast at the same time!!
	// After Freya players can control more than one tamed beast.
	private Collection<TamedBeast> _tamedBeast = null;
	
	private boolean _minimapAllowed = false;
	
	// The client radar needs to be better integrated and saved or loaded.
	private final Radar _radar;
	
	private ScheduledFuture<?> _taskWarnUserTakeBreak;
	
	// Party matching
	// private int _partymatching = 0;
	private int _partyroom = 0;
	// private int _partywait = 0;
	
	// Clan related attributes
	/** The Clan Identifier of the Player */
	private int _clanId;
	
	/** The Clan object of the Player */
	private Clan _clan;
	
	/** Apprentice and Sponsor IDs */
	private int _apprentice = 0;
	private int _sponsor = 0;
	
	private long _clanJoinExpiryTime;
	private long _clanCreateExpiryTime;
	
	private int _powerGrade = 0;
	private ClanPrivileges _clanPrivileges = new ClanPrivileges();
	
	/** Player's pledge class (knight, Baron, etc.) */
	private int _pledgeClass = 0;
	private int _pledgeType = 0;
	
	/** Level at which the player joined the clan as an academy member */
	private int _lvlJoinedAcademy = 0;
	
	private int _wantsPeace = 0;
	
	// Death Penalty Buff Level
	private final DeathPenalty _deathPenalty = new DeathPenalty(this);
	
	// charges
	private final AtomicInteger _charges = new AtomicInteger();
	private ScheduledFuture<?> _chargeTask = null;
	
	// Absorbed Souls
	private int _souls = 0;
	private ScheduledFuture<?> _soulTask = null;
	
	// WorldPosition used by TARGET_SIGNET_GROUND
	private Location _currentSkillWorldPosition;
	
	private AccessLevel _accessLevel;
	
	private boolean _messageRefusal = false; // message refusal mode
	
	private boolean _silenceMode = false; // silence mode
	private List<Integer> _silenceModeExcluded; // silence mode
	private boolean _dietMode = false; // ignore weight penalty
	private boolean _tradeRefusal = false; // Trade refusal
	private boolean _exchangeRefusal = false; // Exchange refusal
	
	private Party _party;
	PartyDistributionType _partyDistributionType;
	
	// This is needed to find the inviting player for Party response.
	// There can only be one active party request at once.
	private Player _activeRequester;
	private long _requestExpireTime = 0;
	private final RequestPartner _request = new RequestPartner(this);
	private Item _arrowItem;
	private Item _boltItem;
	
	// Used for protection after teleport.
	private long _spawnProtectEndTime = 0;
	private long _teleportProtectEndTime = 0;
	
	// Protects a char from aggro mobs when getting up from fake death.
	private long _recentFakeDeathEndTime = 0;
	private final Set<Integer> _fakeDeathWatchers = ConcurrentHashMap.newKeySet();
	private boolean _isFakeDeath;
	
	/** The fists Weapon of the Player (used when no weapon is equipped) */
	private Weapon _fistsWeaponItem;
	
	private final Map<Integer, String> _chars = new LinkedHashMap<>();
	
	// private byte _updateKnownCounter = 0;
	
	private int _expertiseArmorPenalty = 0;
	private int _expertiseWeaponPenalty = 0;
	private int _expertisePenaltyBonus = 0;
	
	private boolean _isEnchanting = false;
	private int _activeEnchantItemId = ID_NONE;
	private int _activeEnchantSupportItemId = ID_NONE;
	private int _activeEnchantAttrItemId = ID_NONE;
	private long _activeEnchantTimestamp = 0;
	
	protected boolean _inventoryDisable = false;
	/** Player's cubics. */
	private final CubicList _cubics = new CubicList(this);
	/** Active shots. */
	protected Set<Integer> _activeSoulShots = ConcurrentHashMap.newKeySet(1);
	
	/** Event parameters */
	private boolean _isRegisteredOnEvent = false;
	private boolean _isOnSoloEvent = false;
	private boolean _isOnEvent = false;
	
	private byte _handysBlockCheckerEventArena = -1;
	private KrateiArena _krateiArena = null;
	private int _ucKills = 0;
	private int _ucDeaths = 0;
	private int _ucState = 0;
	public static final int UC_STATE_NONE = 0;
	public static final int UC_STATE_POINT = 1;
	public static final int UC_STATE_ARENA = 2;
	
	/** new loto ticket **/
	private final int[] _loto = new int[5];
	/** New race ticket. */
	private final int[] _raceTickets = new int[2];
	
	private final BlockList _blockList = new BlockList(this);
	
	private Fish _fish;
	private Item _lure;
	private Fishing _fishCombat;
	private boolean _fishing = false;
	private int _fishX = 0;
	private int _fishY = 0;
	private int _fishZ = 0;
	
	private ScheduledFuture<?> _taskRentPet;
	private ScheduledFuture<?> _taskWater;
	
	/** Last Html Npcs, 0 = last html was not bound to an npc */
	private final int[] _htmlActionOriginObjectIds = new int[HtmlActionScope.values().length];
	/**
	 * Origin of the last incoming html action request.<br>
	 * This can be used for htmls continuing the conversation with an npc.
	 */
	private int _lastHtmlActionOriginObjId;
	
	/** Bypass validations */
	@SuppressWarnings("unchecked")
	private final List<String>[] _htmlActionCaches = new List[HtmlActionScope.values().length];
	
	private Forum _forumMail;
	private Forum _forumMemo;
	
	/** Current skill in use. Note that Creature has _lastSkillCast, but this has the button presses */
	private SkillUseHolder _currentSkill;
	private SkillUseHolder _currentPetSkill;
	
	/** Skills queued because a skill is already in progress */
	private SkillUseHolder _queuedSkill;
	
	private int _cursedWeaponEquippedId = 0;
	private boolean _combatFlagEquippedId = false;
	
	private boolean _canRevive = true;
	private int _reviveRequested = 0;
	private double _revivePower = 0;
	private boolean _revivePet = false;
	
	private double _cpUpdateIncCheck = .0;
	private double _cpUpdateDecCheck = .0;
	private double _cpUpdateInterval = .0;
	private double _mpUpdateIncCheck = .0;
	private double _mpUpdateDecCheck = .0;
	private double _mpUpdateInterval = .0;
	
	private double _originalCp = .0;
	private double _originalHp = .0;
	private double _originalMp = .0;
	
	/** Char Coords from Client */
	private int _clientX;
	private int _clientY;
	private int _clientZ;
	private int _clientHeading;
	
	private int _multiSocialTarget = 0;
	private int _multiSociaAction = 0;
	
	private MovieHolder _movieHolder = null;
	
	private String _adminConfirmCmd = null;
	
	private volatile long _lastItemAuctionInfoRequest = 0;
	
	private long _pvpFlagLasts;
	
	private long _notMoveUntil = 0;
	
	/** Map containing all custom skills of this player. */
	private Map<Integer, Skill> _customSkills = null;
	
	private volatile int _actionMask;
	
	private Map<Stat, Double> _servitorShare;
	
	/**
	 * Initializes a new {@code Player} instance with the provided data.<br>
	 * This constructor sets up the basic player properties and internal systems.
	 * @param objectId The unique identifier for the player object.
	 * @param template The {@code PlayerTemplate} containing base data.
	 * @param accountName The name of the associated account.
	 * @param app The {@code PlayerAppearance} used to define the character's look.
	 */
	private Player(int objectId, PlayerTemplate template, String accountName, PlayerAppearance app)
	{
		super(objectId, template);
		setInstanceType(InstanceType.Player);
		initCharStatusUpdateValues();
		initPcStatusUpdateValues();
		
		for (int i = 0; i < _htmlActionCaches.length; ++i)
		{
			_htmlActionCaches[i] = new ArrayList<>();
		}
		
		_accountName = accountName;
		app.setOwner(this);
		_appearance = app;
		
		// Create an AI.
		getAI();
		
		// Create a Radar object.
		_radar = new Radar(this);
		startVitalityTask();
	}
	
	/**
	 * Creates a new {@code Player} instance with a generated unique ID.<br>
	 * This constructor uses the provided template and appearance data.
	 * @param template The {@code PlayerTemplate} containing base character data.
	 * @param accountName The name of the user account.
	 * @param app The {@code PlayerAppearance} defining the visual look.
	 */
	private Player(PlayerTemplate template, String accountName, PlayerAppearance app)
	{
		this(IdManager.getInstance().getNextId(), template, accountName, app);
	}
	
	/**
	 * Updates the last recorded timestamp for the {@code pvpFlag}.<br>
	 * This value is used to track when the PvP status was last modified.
	 * @param time The new timestamp to set for the PvP flag.
	 */
	public void setPvpFlagLasts(long time)
	{
		_pvpFlagLasts = time;
	}
	
	/**
	 * Retrieves the last time the {@code pvpFlag} was updated.<br>
	 * This value is returned as a {@code long} timestamp.
	 * @return The last update time for the PvP flag.
	 */
	public long getPvpFlagLasts()
	{
		return _pvpFlagLasts;
	}
	
	/**
	 * Enables the PvP flag for this player.<br>
	 * This method sets the status to {@code 1}.<br>
	 * It also registers this player with the {@code PvpFlagTaskManager}.
	 */
	public void startPvPFlag()
	{
		updatePvPFlag(1);
		PvpFlagTaskManager.getInstance().add(this);
	}
	
	/**
	 * Stops the PvP registration task for this player.<br>
	 * This method removes the current player from the {@code PvpFlagTaskManager}.
	 */
	public void stopPvpRegTask()
	{
		PvpFlagTaskManager.getInstance().remove(this);
	}
	
	/**
	 * Stops the PvP registration task.<br>
	 * Sets the PvP flag value to {@code 0}.
	 */
	public void stopPvPFlag()
	{
		stopPvpRegTask();
		updatePvPFlag(0);
	}
	
	// L2JMOD Wedding
	private boolean _married = false;
	private int _partnerId = 0;
	private int _coupleId = 0;
	private boolean _engagerequest = false;
	private int _engageid = 0;
	private boolean _marryrequest = false;
	private boolean _marryaccepted = false;
	
	// Item Mall
	private static final String GAME_POINTS_VAR = "PRIME_POINTS"; // Keep compatibility with later clients.
	
	// Save responder name for log it.
	private String _lastPetitionGmName = null;
	
	private boolean _hasCharmOfCourage = false;
	private ScheduledFuture<?> _charmOfCourageTask;
	
	private final AutoPlaySettingsHolder _autoPlaySettings = new AutoPlaySettingsHolder();
	private final AutoUseSettingsHolder _autoUseSettings = new AutoUseSettingsHolder();
	private final AtomicBoolean _autoPlaying = new AtomicBoolean();
	
	private final List<ScriptTimer> _scriptTimers = new ArrayList<>();
	
	// Selling buffs system
	private boolean _isSellingBuffs = false;
	private List<SellBuffHolder> _sellingBuffs = null;
	
	/**
	 * Checks if the player is currently selling buffs.
	 * @return {@code true} if the player is selling buffs, {@code false} otherwise.
	 */
	public boolean isSellingBuffs()
	{
		return _isSellingBuffs;
	}
	
	/**
	 * Updates the status of whether selling buffs is enabled.<br>
	 * This method sets the internal flag to {@code true} or {@code false}.
	 * @param value The new state for selling buffs.
	 */
	public void setSellingBuffs(boolean value)
	{
		_isSellingBuffs = value;
	}
	
	/**
	 * Retrieves the list of active selling buffs.<br>
	 * This method ensures that a non-null {@code List} is returned.
	 * @return a {@code List} of {@code SellBuffHolder} objects.
	 */
	public List<SellBuffHolder> getSellingBuffs()
	{
		if (_sellingBuffs == null)
		{
			_sellingBuffs = new ArrayList<>();
		}
		
		return _sellingBuffs;
	}
	
	/**
	 * Creates a new {@code Player} instance based on the provided template.<br>
	 * This method initializes the character data and saves it to the database.<br>
	 * It returns {@code null} if the database operation fails.
	 * @param template The {@code PlayerTemplate} used to define the character's base stats.
	 * @param accountName The name of the account this player belongs to.
	 * @param name The display name of the character.
	 * @param app The {@code PlayerAppearance} data for the character.
	 * @return A new {@code Player} object if successful, or {@code null} otherwise.
	 */
	public static Player create(PlayerTemplate template, String accountName, String name, PlayerAppearance app)
	{
		// Create a new Player with an account name.
		final Player player = new Player(template, accountName, app);
		
		// Set the name of the Player.
		player.setName(name);
		
		// Set Character's create time.
		player.setCreateDate(Calendar.getInstance());
		
		// Set the base class ID to that of the actual class ID.
		player.setBaseClass(player.getPlayerClass());
		
		// Kept for backwards compatibility.
		player.setNewbie(1);
		
		// Give 20 recommendations.
		player.getRecommendations().setLeft(20);
		
		// Add the player in the characters table of the database.
		return player.createDb() ? player : null;
	}
	
	/**
	 * Retrieves the name of the account associated with this player.<br>
	 * It returns the local {@code _accountName} if no client is connected.<br>
	 * Otherwise, it retrieves the name from the active {@code _client}.
	 * @return The account name as a {@code String}.
	 */
	public String getAccountName()
	{
		return _client == null ? _accountName : _client.getAccountName();
	}
	
	/**
	 * Retrieves the account name associated with this player.<br>
	 * This method returns the {@code String} value stored in the internal account name field.
	 * @return The account name of the player as a {@code String}.
	 */
	public String getAccountNamePlayer()
	{
		return _accountName;
	}
	
	/**
	 * Retrieves the characters associated with this account.
	 * @return a {@code Map<Integer, String>} where keys are character IDs and values are names.
	 */
	public Map<Integer, String> getAccountChars()
	{
		return _chars;
	}
	
	/**
	 * Calculates the relationship status between this player and a target {@code Player}.<br>
	 * It checks for clan, party, siege, and war statuses to determine the connection.
	 * @param target The {@code Player} to check the relationship against.
	 * @return An integer bitmask representing all active relations.
	 */
	public int getRelation(Player target)
	{
		final Clan clan = getClan();
		final Party party = getParty();
		final Clan targetClan = target.getClan();
		int result = 0;
		if (clan != null)
		{
			result |= RelationChanged.RELATION_CLAN_MEMBER;
			if (clan == targetClan)
			{
				result |= RelationChanged.RELATION_CLAN_MATE;
			}
			
			if (getAllyId() != 0)
			{
				result |= RelationChanged.RELATION_ALLY_MEMBER;
			}
		}
		
		if (isClanLeader())
		{
			result |= RelationChanged.RELATION_LEADER;
		}
		
		if ((party != null) && (party == target.getParty()))
		{
			result |= RelationChanged.RELATION_HAS_PARTY;
			final List<Player> members = party.getMembers();
			final int memberCount = members.size();
			for (int i = 0; i < memberCount; i++)
			{
				if (members.get(i) != this)
				{
					continue;
				}
				
				switch (i)
				{
					case 0:
					{
						result |= RelationChanged.RELATION_PARTYLEADER; // 0x10
						break;
					}
					case 1:
					{
						result |= RelationChanged.RELATION_PARTY4; // 0x8
						break;
					}
					case 2:
					{
						result |= RelationChanged.RELATION_PARTY3 + RelationChanged.RELATION_PARTY2 + RelationChanged.RELATION_PARTY1; // 0x7
						break;
					}
					case 3:
					{
						result |= RelationChanged.RELATION_PARTY3 + RelationChanged.RELATION_PARTY2; // 0x6
						break;
					}
					case 4:
					{
						result |= RelationChanged.RELATION_PARTY3 + RelationChanged.RELATION_PARTY1; // 0x5
						break;
					}
					case 5:
					{
						result |= RelationChanged.RELATION_PARTY3; // 0x4
						break;
					}
					case 6:
					{
						result |= RelationChanged.RELATION_PARTY2 + RelationChanged.RELATION_PARTY1; // 0x3
						break;
					}
					case 7:
					{
						result |= RelationChanged.RELATION_PARTY2; // 0x2
						break;
					}
					case 8:
					{
						result |= RelationChanged.RELATION_PARTY1; // 0x1
						break;
					}
				}
			}
		}
		
		if (_siegeState != 0)
		{
			if (TerritoryWarManager.getInstance().getRegisteredTerritoryId(this) != 0)
			{
				result |= RelationChanged.RELATION_TERRITORY_WAR;
			}
			else
			{
				result |= RelationChanged.RELATION_INSIEGE;
				// A cursed weapon owner sees every siege participant as an enemy.
				if ((getSiegeState() != target.getSiegeState()) || target.isCursedWeaponEquipped())
				{
					result |= RelationChanged.RELATION_ENEMY;
				}
				else
				{
					result |= RelationChanged.RELATION_ALLY;
				}
				
				if (_siegeState == 1)
				{
					result |= RelationChanged.RELATION_ATTACKER;
				}
			}
		}
		
		if ((clan != null) && (targetClan != null))
		{
			if ((target.getPledgeType() != Clan.SUBUNIT_ACADEMY) && (getPledgeType() != Clan.SUBUNIT_ACADEMY) && targetClan.isAtWarWith(clan.getId()))
			{
				result |= RelationChanged.RELATION_1SIDED_WAR;
				if (clan.isAtWarWith(targetClan.getId()))
				{
					result |= RelationChanged.RELATION_MUTUAL_WAR;
				}
			}
		}
		
		if (_handysBlockCheckerEventArena != -1)
		{
			result |= RelationChanged.RELATION_INSIEGE;
			final ArenaParticipantsHolder holder = HandysBlockCheckerManager.getInstance().getHolder(getBlockCheckerArena());
			if (holder.getPlayerTeam(this) == 0)
			{
				result |= RelationChanged.RELATION_ENEMY;
			}
			else
			{
				result |= RelationChanged.RELATION_ALLY;
			}
			
			result |= RelationChanged.RELATION_ATTACKER;
		}
		
		return result;
	}
	
	/**
	 * Loads a {@code Player} object from the database using its unique identifier.<br>
	 * This method retrieves and restores all data associated with the given ID.
	 * @param objectId The unique database ID of the player to load.
	 * @return The loaded {@code Player} instance.
	 */
	public static Player load(int objectId)
	{
		return restore(objectId);
	}
	
	/**
	 * Initializes the update intervals and check values for CP and MP.<br>
	 * These values are used to calculate how often status updates occur based on maximum stats.
	 */
	private void initPcStatusUpdateValues()
	{
		final int maxCp = getMaxCp();
		_cpUpdateInterval = maxCp / 352.0;
		_cpUpdateIncCheck = maxCp;
		_cpUpdateDecCheck = maxCp - _cpUpdateInterval;
		
		final int maxMp = getMaxMp();
		_mpUpdateInterval = maxMp / 352.0;
		_mpUpdateIncCheck = maxMp;
		_mpUpdateDecCheck = maxMp - _mpUpdateInterval;
	}
	
	/**
	 * Retrieves the statistics for the player.<br>
	 * This method calls the parent class to get the {@code PlayerStat}.
	 * @return the {@code PlayerStat} object.
	 */
	@Override
	public PlayerStat getStat()
	{
		return (PlayerStat) super.getStat();
	}
	
	/**
	 * Initializes the character statistics for this player.<br>
	 * This method creates a new {@code PlayerStat} object and assigns it to the current instance.
	 */
	@Override
	public void initCharStat()
	{
		setStat(new PlayerStat(this));
	}
	
	/**
	 * Retrieves the current status of the player.<br>
	 * This method calls the {@code getStatus()} method from the parent class.
	 * @return the {@code PlayerStatus} object for this player.
	 */
	@Override
	public PlayerStatus getStatus()
	{
		return (PlayerStatus) super.getStatus();
	}
	
	/**
	 * Initializes the {@code PlayerStatus} for this character.<br>
	 * This method creates a new instance of {@code PlayerStatus} using the current object.<br>
	 * It is used to set up the status data when the character is loaded.
	 */
	@Override
	public void initCharStatus()
	{
		setStatus(new PlayerStatus(this));
	}
	
	/**
	 * Retrieves the current appearance of the player.<br>
	 * This method returns the {@code PlayerAppearance} object associated with this character.
	 * @return the {@code PlayerAppearance} of the player.
	 */
	public PlayerAppearance getAppearance()
	{
		return _appearance;
	}
	
	/**
	 * Retrieves the base template for this player.<br>
	 * It returns the template of the original class if it exists.<br>
	 * Otherwise, it returns the template for the base class.
	 * @return the {@code PlayerTemplate} associated with the player's class.
	 */
	public PlayerTemplate getBaseTemplate()
	{
		return PlayerTemplateData.getInstance().getTemplate(_baseClass);
	}
	
	/**
	 * Retrieves the template associated with this player.<br>
	 * This method returns a {@code PlayerTemplate} object.
	 * @return the {@code PlayerTemplate} for this entity
	 */
	@Override
	public PlayerTemplate getTemplate()
	{
		return (PlayerTemplate) super.getTemplate();
	}
	
	/**
	 * Updates the template for this player.<br>
	 * This method retrieves and sets the data from a {@code PlayerTemplate}.
	 * @param newclass The class identifier used to find the new template.
	 */
	public void setTemplate(PlayerClass newclass)
	{
		super.setTemplate(PlayerTemplateData.getInstance().getTemplate(newclass));
	}
	
	/**
	 * Initializes the artificial intelligence for this player.<br>
	 * This method creates and returns a new {@code PlayerAI} instance.
	 * @return the initialized {@code CreatureAI} object.
	 */
	@Override
	protected CreatureAI initAI()
	{
		return new PlayerAI(this);
	}
	
	/**
	 * Retrieves the current level of the player.<br>
	 * This method fetches the level from the {@code PlayerStat} object.
	 * @return The integer value representing the player's level.
	 */
	@Override
	public int getLevel()
	{
		return getStat().getLevel();
	}
	
	/**
	 * Retrieves the level modifier for this actor.<br>
	 * This method checks if the actor is currently transformed.<br>
	 * If a transformation exists, it returns the modifier from that transformation.<br>
	 * Otherwise, it returns the base level modifier from the parent class.
	 * @return The level modifier as a {@code double}.
	 */
	@Override
	public double getLevelMod()
	{
		if (isTransformed())
		{
			final double levelMod = getTransformation().getLevelMod(this);
			if (levelMod > -1)
			{
				return levelMod;
			}
		}
		
		return super.getLevelMod();
	}
	
	/**
	 * Retrieves the current newbie status of the player.<br>
	 * This value indicates whether the character is currently classified as a newbie.
	 * @return The integer value representing the newbie status.
	 */
	public int getNewbie()
	{
		return _newbie;
	}
	
	/**
	 * Updates the reward value for new players.<br>
	 * This method sets the {@code _newbie} field to a specific amount.
	 * @param newbieRewards The number of rewards to assign to new players.
	 */
	public void setNewbie(int newbieRewards)
	{
		_newbie = newbieRewards;
	}
	
	/**
	 * Sets the base class for this actor.<br>
	 * This value determines the primary template used for the entity.
	 * @param baseClass The {@code int} ID of the base class to set.
	 */
	public void setBaseClass(int baseClass)
	{
		_baseClass = baseClass;
	}
	
	/**
	 * Sets the base class ID for the player.<br>
	 * This method updates the internal {@code _baseClass} field.
	 * @param playerClass The {@code PlayerClass} object containing the new ID.
	 */
	public void setBaseClass(PlayerClass playerClass)
	{
		_baseClass = playerClass.getId();
	}
	
	/**
	 * Checks if the player is currently in a store mode.<br>
	 * This method returns {@code true} if the private store type is not {@code NONE}.
	 * @return {@code true} if the player is in a store; {@code false} otherwise.
	 */
	public boolean isInStoreMode()
	{
		return _privateStoreType != PrivateStoreType.NONE;
	}
	
	/**
	 * Checks if the player is currently in the crafting state.
	 * @return {@code true} if the player is crafting, {@code false} otherwise.
	 */
	public boolean isCrafting()
	{
		return _isCrafting;
	}
	
	/**
	 * Updates the crafting status of the actor.<br>
	 * This method sets whether the character is currently engaged in crafting.
	 * @param isCrafting The new crafting state to set. Use {@code true} for active and {@code false} for inactive.
	 */
	public void setCrafting(boolean isCrafting)
	{
		_isCrafting = isCrafting;
	}
	
	/**
	 * Retrieves the recipe book of this player.
	 * @return the {@code RecipeBook} of this player.
	 */
	public RecipeBook getRecipeBook()
	{
		return _recipeBook;
	}
	
	/**
	 * Retrieves the ID of the last quest NPC object.<br>
	 * This value is used to track the most recent interaction with a quest NPC.
	 * @return The unique identifier for the last quest NPC object.
	 */
	public int getLastQuestNpcObject()
	{
		return _questNpcObject;
	}
	
	/**
	 * Updates the ID of the last quest NPC object.<br>
	 * This value is used to track progress in quests.
	 * @param npcId The unique identifier for the NPC object.
	 */
	public void setLastQuestNpcObject(int npcId)
	{
		_questNpcObject = npcId;
	}
	
	/**
	 * Retrieves the current state of a specific quest.<br>
	 * This method looks up the quest in the internal collection.
	 * @param quest The unique identifier for the quest.
	 * @return The {@code QuestState} associated with the provided quest, or {@code null} if not found.
	 */
	public QuestState getQuestState(String quest)
	{
		return _quests.get(quest);
	}
	
	/**
	 * Updates the quest state for a specific quest.<br>
	 * This method adds or replaces the {@code QuestState} in the internal quest map.
	 * @param qs The {@code QuestState} object to be stored.
	 */
	public void setQuestState(QuestState qs)
	{
		_quests.put(qs.getQuestName(), qs);
	}
	
	/**
	 * Checks if the actor has a specific quest in their progress.
	 * @param quest The unique identifier of the quest to check.
	 * @return {@code true} if the quest exists, otherwise {@code false}.
	 */
	public boolean hasQuestState(String quest)
	{
		return _quests.containsKey(quest);
	}
	
	/**
	 * Removes a specific quest from the player's active quests.<br>
	 * This method updates the internal {@code _quests} collection.
	 * @param quest The unique identifier of the quest to remove.
	 */
	public void delQuestState(String quest)
	{
		_quests.remove(quest);
	}
	
	/**
	 * Retrieves a list of all active quests for the player.<br>
	 * This method filters out null states and unstarted quests.<br>
	 * It only includes quests with an ID between 1 and 19999.
	 * @return A {@code List} of {@code Quest} objects that are currently active.
	 */
	public List<Quest> getAllActiveQuests()
	{
		final List<Quest> quests = new ArrayList<>();
		for (QuestState qs : _quests.values())
		{
			if ((qs == null) || (qs.getQuest() == null) || !qs.isStarted())
			{
				continue;
			}
			
			// Ignore other scripts.
			final Quest quest = qs.getQuest();
			final int questId = quest.getId();
			if ((questId > 19999) || (questId < 1))
			{
				continue;
			}
			
			quests.add(quest);
		}
		
		return quests;
	}
	
	/**
	 * Processes a specific event for a given script.<br>
	 * This method checks if the player is near the correct NPC to trigger the action.<br>
	 * If the conditions are met, it notifies the quest of the event.
	 * @param scriptName The name of the script to process.
	 * @param event The specific event identifier to trigger.
	 */
	public void processScriptEvent(String scriptName, String event)
	{
		final Quest quest = ScriptManager.getInstance().getScript(scriptName);
		if ((quest == null) || (event == null) || event.isEmpty())
		{
			return;
		}
		
		final Npc target = _lastFolkNpc;
		if ((target != null) && isInsideRadius3D(target, Npc.INTERACTION_DISTANCE))
		{
			quest.notifyEvent(event, target, this);
		}
		else if (_questNpcObject > 0)
		{
			final WorldObject object = World.findObject(getLastQuestNpcObject());
			if ((object != null) && object.isNpc() && isInsideRadius3D(object, Npc.INTERACTION_DISTANCE))
			{
				final Npc npc = object.asNpc();
				quest.notifyEvent(event, npc, this);
			}
		}
	}
	
	/** List of all QuestState instance that needs to be notified of this Player's or its pet's death */
	private final Collection<QuestState> _notifyQuestOfDeathList = ConcurrentHashMap.newKeySet();
	
	/**
	 * Adds a quest to the list of quests that notify the player upon death.<br>
	 * This method checks if the {@code QuestState} is already present before adding it.<br>
	 * It returns early if the provided {@code QuestState} is {@code null}.
	 * @param qs The {@code QuestState} to be added.
	 */
	public void addNotifyQuestOfDeath(QuestState qs)
	{
		if (qs == null)
		{
			return;
		}
		
		if (!_notifyQuestOfDeathList.contains(qs))
		{
			_notifyQuestOfDeathList.add(qs);
		}
	}
	
	/**
	 * Removes a specific quest state from the notification list.<br>
	 * This method checks if both the {@code QuestState} and the internal list are not {@code null}.<br>
	 * If they exist, it removes the provided {@code QuestState} object.
	 * @param qs The {@code QuestState} to be removed from the notification list.
	 */
	public void removeNotifyQuestOfDeath(QuestState qs)
	{
		if (qs == null)
		{
			return;
		}
		
		_notifyQuestOfDeathList.remove(qs);
	}
	
	/**
	 * Retrieves the list of quests that should notify the player upon a death.
	 * @return A {@code Collection} of {@code QuestState} objects.
	 */
	public Collection<QuestState> getNotifyQuestOfDeath()
	{
		return _notifyQuestOfDeathList;
	}
	
	/**
	 * Checks if the list of quests to notify on death is empty.<br>
	 * It returns {@code true} if the list contains no items.
	 * @return {@code true} if there are no quest notifications, {@code false} otherwise.
	 */
	public boolean isNotifyQuestOfDeathEmpty()
	{
		return _notifyQuestOfDeathList.isEmpty();
	}
	
	/**
	 * Restores the player's shortcut settings.<br>
	 * This method calls {@code restoreMe()} on the {@code _shortcuts} object.
	 */
	private void restoreShortcuts()
	{
		_shortcuts.restoreMe();
	}
	
	/**
	 * Retrieves all shortcuts associated with the actor.<br>
	 * This method returns a collection of {@code Shortcut} objects.
	 * @return A {@code Collection} containing all {@code Shortcut} items.
	 */
	public Collection<Shortcut> getAllShortcuts()
	{
		return _shortcuts.getAllShortcuts();
	}
	
	/**
	 * Retrieves a specific shortcut based on its position.<br>
	 * This method looks up the item in the provided slot and page.
	 * @param slot The index of the shortcut slot.
	 * @param page The page number where the shortcut is located.
	 * @return The {@code Shortcut} object found at the specified location.
	 */
	public Shortcut getShortcut(int slot, int page)
	{
		return _shortcuts.getShortcut(slot, page);
	}
	
	/**
	 * Adds a new shortcut to the current list.<br>
	 * This method registers the provided {@code Shortcut} object.
	 * @param shortcut The {@code Shortcut} to be registered.
	 */
	public void registerShortcut(Shortcut shortcut)
	{
		_shortcuts.registerShortcut(shortcut);
	}
	
	/**
	 * Updates the shortcut information for a specific skill.<br>
	 * This method synchronizes the skill data with the player's shortcuts.
	 * @param skillId The unique identifier of the skill to update.
	 * @param skillLevel The current level of the skill being updated.
	 */
	public void updateShortcuts(int skillId, int skillLevel)
	{
		_shortcuts.updateShortcuts(skillId, skillLevel);
	}
	
	/**
	 * Removes a shortcut from the specified location.<br>
	 * This method updates the internal shortcuts list for the player.
	 * @param slot The index of the shortcut slot to clear.
	 * @param page The page number where the shortcut is located.
	 */
	public void deleteShortcut(int slot, int page)
	{
		_shortcuts.deleteShortcut(slot, page);
	}
	
	/**
	 * Adds a new macro to the internal registry.<br>
	 * This allows the system to recognize and execute the provided {@code Macro}.
	 * @param macro The {@code Macro} object to register.
	 */
	public void registerMacro(Macro macro)
	{
		_macros.registerMacro(macro);
	}
	
	/**
	 * Removes a specific macro from the player's list.<br>
	 * This method uses the unique identifier to locate and delete the entry.
	 * @param id The unique {@code int} identifier of the macro to be removed.
	 */
	public void deleteMacro(int id)
	{
		_macros.deleteMacro(id);
	}
	
	/**
	 * Retrieves the list of macros associated with this actor.
	 * @return a {@code MacroList} containing all current macros.
	 */
	public MacroList getMacros()
	{
		return _macros;
	}
	
	/**
	 * Updates the current siege state of the player.<br>
	 * This method sets the internal {@code _siegeState} variable.
	 * @param siegeState The new siege state value to apply.
	 */
	public void setSiegeState(byte siegeState)
	{
		// Clan Academy members take no part in sieges.
		_siegeState = isAcademyMember() ? 0 : siegeState;
	}
	
	/**
	 * Retrieves the current siege state of the player.
	 * @return The {@code byte} value representing the siege state.
	 */
	@Override
	public byte getSiegeState()
	{
		return _siegeState;
	}
	
	/**
	 * Sets the side of the siege for this actor.<br>
	 * This updates the {@code _siegeSide} field with a new value.
	 * @param value The integer representing the siege side.
	 */
	public void setSiegeSide(int value)
	{
		_siegeSide = value;
	}
	
	/**
	 * Checks if the actor is registered on a specific siege field.<br>
	 * It returns {@code true} if the side matches or falls within a neutral range.
	 * @param value The siege side identifier to check against.
	 * @return {@code true} if the actor belongs to the specified side; {@code false} otherwise.
	 */
	public boolean isRegisteredOnThisSiegeField(int value)
	{
		return (_siegeSide == value) || ((_siegeSide >= 81) && (_siegeSide <= 89));
	}
	
	/**
	 * Retrieves the current siege side of the player.<br>
	 * This value indicates which team or faction the player belongs to during a siege event.
	 * @return The integer representing the siege side.
	 */
	@Override
	public int getSiegeSide()
	{
		return _siegeSide;
	}
	
	/**
	 * Checks if the target is an ally during a siege.<br>
	 * This method verifies that both entities are in the same siege zone and share the same side.<br>
	 * It also validates specific victory conditions for attackers.
	 * @param target The {@code WorldObject} to check against.
	 * @return {@code true} if the target is a friend, {@code false} otherwise.
	 */
	public boolean isSiegeFriend(WorldObject target)
	{
		// If i'm natural or not in siege zone, not friends.
		if ((_siegeState == 0) || !isInsideZone(ZoneId.SIEGE))
		{
			return false;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(_siegeSide);
		if (castle == null)
		{
			return false;
		}
		
		// If target isn't a player, is self.
		final Player targetPlayer = target.asPlayer();
		if ((targetPlayer == null) || (targetPlayer == this))
		{
			return false;
		}
		
		// If target isn't on same siege or not on same state, not friends.
		final int targetSiegeState = targetPlayer.getSiegeState();
		if ((targetPlayer.getSiegeSide() != _siegeSide) || (_siegeState != targetSiegeState))
		{
			return false;
		}
		
		if (_siegeState == 1)
		{
			// Check first castle mid victory.
			if (!castle.isFirstMidVictory() && (_siegeState == targetSiegeState))
			{
				return true;
			}
			
			// Attackers are considered friends only if castle has no owner.
			return castle.getOwner() == null;
		}
		
		// Both are defenders, friends.
		return true;
	}
	
	/**
	 * Checks if the target is registered on the opposite side of the same siege.<br>
	 * Siege enemies keep this status outside the battlefield.
	 * @param target The {@code Player} to check.
	 * @return {@code true} if both are registered on opposite sides of the same siege, {@code false} otherwise.
	 */
	public boolean isSiegeEnemy(Player target)
	{
		return (_siegeState != 0) && (target.getSiegeState() != 0) && (_siegeSide == target.getSiegeSide()) && (_siegeState != target.getSiegeState());
	}
	
	/**
	 * Sets the player's PvP flag status.<br>
	 * This method updates the {@code _pvpFlag} field with a new value.
	 * @param pvpFlag The new integer value for the PvP flag.
	 */
	public void setPvpFlag(int pvpFlag)
	{
		_pvpFlag = (byte) pvpFlag;
	}
	
	/**
	 * Retrieves the current PvP flag status.<br>
	 * This value indicates if the player is currently in a PvP state.
	 * @return The {@code byte} value of the PvP flag.
	 */
	@Override
	public byte getPvpFlag()
	{
		return _pvpFlag;
	}
	
	/**
	 * Updates the PvP flag for this player.<br>
	 * This method synchronizes the change with other players and summons.<br>
	 * It broadcasts the new status to nearby visible objects.
	 * @param value The new PvP flag value to set.
	 */
	@Override
	public void updatePvPFlag(int value)
	{
		if (_pvpFlag == value)
		{
			return;
		}
		
		setPvpFlag(value);
		
		updateUserInfo();
		
		// If this player has a pet update the pets pvp flag as well.
		if (hasSummon())
		{
			sendPacket(new RelationChanged(_summon, getRelation(this), false));
		}
		
		World.forEachVisibleObject(this, Player.class, target ->
		{
			if (!isVisibleFor(target))
			{
				return;
			}
			
			final int relation = getRelation(target);
			final boolean autoAttackable = isAutoAttackable(target);
			target.sendPacket(new RelationChanged(this, relation, autoAttackable));
			if (hasSummon())
			{
				target.sendPacket(new RelationChanged(_summon, relation, autoAttackable));
			}
		});
	}
	
	/**
	 * Updates the current zone status for this entity.<br>
	 * This method checks if the entity has moved far enough to require a new validation.<br>
	 * It also handles specific logic for water states and special zones like Siege or PVP.
	 * @param force If {@code true}, the validation is performed immediately regardless of distance.
	 */
	@Override
	public void revalidateZone(boolean force)
	{
		// Cannot validate if not in a world region (happens during teleport).
		if (getWorldRegion() == null)
		{
			return;
		}
		
		// This function is called too often from movement code.
		if (!force && (calculateDistance3D(_lastZoneValidateLocation) < 100))
		{
			return;
		}
		
		final ZoneRegion oldRegion = ZoneManager.getInstance().getRegion(_lastZoneValidateLocation);
		_lastZoneValidateLocation.setXYZ(this);
		
		final ZoneRegion region = ZoneManager.getInstance().getRegion(this);
		region.revalidateZones(this);
		
		// A zone left across a region border is only known by the old region.
		if ((oldRegion != null) && (oldRegion != region))
		{
			oldRegion.revalidateZones(this);
		}
		
		if (GeneralConfig.ALLOW_WATER)
		{
			checkWaterState();
		}
		
		if (isInsideZone(ZoneId.ALTERED))
		{
			if (_lastCompassZone == ExSetCompassZoneCode.ALTEREDZONE)
			{
				return;
			}
			
			_lastCompassZone = ExSetCompassZoneCode.ALTEREDZONE;
			sendPacket(new ExSetCompassZoneCode(ExSetCompassZoneCode.ALTEREDZONE));
		}
		else if (isInsideZone(ZoneId.SIEGE))
		{
			if (_lastCompassZone == ExSetCompassZoneCode.SIEGEWARZONE2)
			{
				return;
			}
			
			_lastCompassZone = ExSetCompassZoneCode.SIEGEWARZONE2;
			sendPacket(new ExSetCompassZoneCode(ExSetCompassZoneCode.SIEGEWARZONE2));
		}
		else if (isInsideZone(ZoneId.PVP))
		{
			if (_lastCompassZone == ExSetCompassZoneCode.PVPZONE)
			{
				return;
			}
			
			_lastCompassZone = ExSetCompassZoneCode.PVPZONE;
			sendPacket(new ExSetCompassZoneCode(ExSetCompassZoneCode.PVPZONE));
		}
		else if (_isIn7sDungeon)
		{
			if (_lastCompassZone == ExSetCompassZoneCode.SEVENSIGNSZONE)
			{
				return;
			}
			
			_lastCompassZone = ExSetCompassZoneCode.SEVENSIGNSZONE;
			sendPacket(new ExSetCompassZoneCode(ExSetCompassZoneCode.SEVENSIGNSZONE));
		}
		else if (isInsideZone(ZoneId.PEACE))
		{
			if (_lastCompassZone == ExSetCompassZoneCode.PEACEZONE)
			{
				return;
			}
			
			_lastCompassZone = ExSetCompassZoneCode.PEACEZONE;
			sendPacket(new ExSetCompassZoneCode(ExSetCompassZoneCode.PEACEZONE));
		}
		else if (isInsideZone(ZoneId.NO_PVP))
		{
			if (_lastCompassZone == ExSetCompassZoneCode.PEACEZONE)
			{
				return;
			}
			
			_lastCompassZone = ExSetCompassZoneCode.PEACEZONE;
			sendPacket(new ExSetCompassZoneCode(ExSetCompassZoneCode.PEACEZONE));
		}
		else
		{
			if (_lastCompassZone == ExSetCompassZoneCode.GENERALZONE)
			{
				return;
			}
			
			if (_lastCompassZone == ExSetCompassZoneCode.SIEGEWARZONE2)
			{
				updatePvPStatus();
			}
			
			_lastCompassZone = ExSetCompassZoneCode.GENERALZONE;
			sendPacket(new ExSetCompassZoneCode(ExSetCompassZoneCode.GENERALZONE));
		}
	}
	
	/**
	 * Checks if the player has learned the Dwarven Craft skill.<br>
	 * It verifies if the skill level for {@code CommonSkill.CREATE_DWARVEN} is at least {@code 1}.
	 * @return {@code true} if the player knows the skill, {@code false} otherwise.
	 */
	public boolean hasDwarvenCraft()
	{
		return getSkillLevel(CommonSkill.CREATE_DWARVEN.getId()) >= 1;
	}
	
	/**
	 * Retrieves the level of the {@code CREATE_DWARVEN} skill.<br>
	 * This method returns the current skill level for dwarven crafting.
	 * @return The integer level of the dwarven craft skill.
	 */
	public int getDwarvenCraft()
	{
		return getSkillLevel(CommonSkill.CREATE_DWARVEN.getId());
	}
	
	/**
	 * Checks if the player has learned the common craft skill.<br>
	 * It verifies if the level of {@code CommonSkill.CREATE_COMMON} is at least {@code 1}.
	 * @return {@code true} if the player can craft, {@code false} otherwise.
	 */
	public boolean hasCommonCraft()
	{
		return getSkillLevel(CommonSkill.CREATE_COMMON.getId()) >= 1;
	}
	
	/**
	 * Retrieves the level of the common craft skill.<br>
	 * This method calls {@code getSkillLevel} using the ID from {@code CommonSkill}.
	 * @return The current level of the common craft skill as an {@code int}.
	 */
	public int getCommonCraft()
	{
		return getSkillLevel(CommonSkill.CREATE_COMMON.getId());
	}
	
	/**
	 * Retrieves the total number of player kills.
	 * @return The current count of {@code pkKills}.
	 */
	public int getPkKills()
	{
		return _pkKills;
	}
	
	/**
	 * Updates the player's total number of PK kills.<br>
	 * This method notifies listeners if the kill count changes.
	 * @param pkKills The new number of PK kills to set.
	 */
	public void setPkKills(int pkKills)
	{
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_PK_CHANGED, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerPKChanged(this, _pkKills, pkKills), this);
		}
		
		_pkKills = pkKills;
	}
	
	/**
	 * Retrieves the current delete timer value.<br>
	 * This value represents the time remaining before an entity is removed.
	 * @return The current {@code long} value of the delete timer.
	 */
	public long getDeleteTimer()
	{
		return _deleteTimer;
	}
	
	/**
	 * Sets the time remaining before this actor is deleted.<br>
	 * This value is stored in the {@code _deleteTimer} field.
	 * @param deleteTimer The amount of time until deletion occurs.
	 */
	public void setDeleteTimer(long deleteTimer)
	{
		_deleteTimer = deleteTimer;
	}
	
	/**
	 * Retrieves the {@code Recommendations} of this player.
	 * @return the {@code Recommendations} of this player.
	 */
	public Recommendations getRecommendations()
	{
		return _recommendations;
	}
	
	/**
	 * Sets the experience value to be restored after death.<br>
	 * This value determines how much {@code exp} a player keeps when they die.
	 * @param exp The amount of experience to store before death.
	 */
	public void setExpBeforeDeath(long exp)
	{
		_expBeforeDeath = exp;
	}
	
	/**
	 * Retrieves the experience amount held by the player before their last death.<br>
	 * This value is used to track progress lost during gameplay.
	 * @return The experience value as a {@code long}.
	 */
	public long getExpBeforeDeath()
	{
		return _expBeforeDeath;
	}
	
	/**
	 * Updates the karma value of the player.<br>
	 * This method handles script notifications and updates world interactions based on the new value.<br>
	 * It ensures that the karma value is never less than {@code 0}.
	 * @param value The new karma value to set.
	 */
	@Override
	public void setKarma(int value)
	{
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_KARMA_CHANGED, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerKarmaChanged(this, getKarma(), value), this);
		}
		
		int karma = value;
		if (karma < 0)
		{
			karma = 0;
		}
		
		final int currentKarma = getKarma();
		if ((currentKarma == 0) && (karma > 0))
		{
			World.forEachVisibleObject(this, Guard.class, object ->
			{
				final CreatureAI ai = object.getAI();
				if (ai.getIntention() == Intention.IDLE)
				{
					ai.setIntentionActive();
				}
			});
		}
		else if ((currentKarma > 0) && (karma == 0))
		{
			// Send a Server->Client StatusUpdate packet with Karma and PvP Flag to the Player and all Player to inform (broadcast).
			setKarmaFlag();
		}
		
		super.setKarma(karma);
		broadcastKarma();
	}
	
	/**
	 * Retrieves the armor penalty value caused by expertise.<br>
	 * This value represents how much armor is reduced due to specific skills.
	 * @return the current {@code int} penalty value.
	 */
	public int getExpertiseArmorPenalty()
	{
		return _expertiseArmorPenalty;
	}
	
	/**
	 * Retrieves the penalty value for expertise weapons.<br>
	 * This value is used to calculate damage reductions or modifiers.
	 * @return the current {@code int} penalty value.
	 */
	public int getExpertiseWeaponPenalty()
	{
		return _expertiseWeaponPenalty;
	}
	
	/**
	 * Retrieves the current expertise penalty bonus.<br>
	 * This value represents the modifier applied to expertise-based actions.
	 * @return The integer value of the expertise penalty bonus.
	 */
	public int getExpertisePenaltyBonus()
	{
		return _expertisePenaltyBonus;
	}
	
	/**
	 * Sets the expertise penalty bonus value.<br>
	 * This updates the {@code _expertisePenaltyBonus} field.
	 * @param bonus The new bonus value to apply.
	 */
	public void setExpertisePenaltyBonus(int bonus)
	{
		_expertisePenaltyBonus = bonus;
	}
	
	/**
	 * Retrieves the current weight penalty for the player.<br>
	 * This value returns {@code 0} if the player is in diet mode.<br>
	 * Otherwise, it returns the stored {@code _curWeightPenalty}.
	 * @return The current weight penalty as an {@code int}.
	 */
	public int getWeightPenalty()
	{
		return _dietMode ? 0 : _curWeightPenalty;
	}
	
	/**
	 * Updates the weight penalty and overloaded status based on current load.<br>
	 * This method calculates the new {@code _curWeightPenalty} using a percentage of the maximum load.<br>
	 * It adjusts the {@code _weightPenaltyModifier} accordingly and broadcasts the updated information.
	 */
	public void refreshOverloaded()
	{
		final int maxLoad = getMaxLoad();
		if (maxLoad > 0)
		{
			final long weightproc = ((getCurrentLoad() - getBonusWeightPenalty()) * 1000L) / maxLoad;
			int newWeightPenalty;
			if ((weightproc < 500) || _dietMode)
			{
				newWeightPenalty = 0;
			}
			else if (weightproc < 666)
			{
				newWeightPenalty = 1;
			}
			else if (weightproc < 800)
			{
				newWeightPenalty = 2;
			}
			else if (weightproc < 1000)
			{
				newWeightPenalty = 3;
			}
			else
			{
				newWeightPenalty = 4;
			}
			
			if (_curWeightPenalty != newWeightPenalty)
			{
				_curWeightPenalty = newWeightPenalty;
				if ((newWeightPenalty > 0) && !_dietMode)
				{
					addSkill(SkillData.getInstance().getSkill(4270, newWeightPenalty));
					setOverloaded(getCurrentLoad() > maxLoad);
				}
				else
				{
					removeSkill(getKnownSkill(4270), false, true);
					setOverloaded(false);
				}
				
				broadcastUserInfo();
				sendPacket(new EtcStatusUpdate(this));
			}
		}
	}
	
	/**
	 * Updates the expertise penalties for the player.<br>
	 * This method checks if {@code PlayerConfig.EXPERTISE_PENALTY} is enabled.<br>
	 * It calculates weapon and armor penalties based on equipped items.<br>
	 * If changes occur, it updates the player skills and sends a status update packet.
	 */
	public void refreshExpertisePenalty()
	{
		if (!PlayerConfig.EXPERTISE_PENALTY)
		{
			return;
		}
		
		final int expertiseLevel = getExpertiseLevel();
		int armorPenalty = 0;
		int weaponPenalty = 0;
		int crystaltype;
		for (Item item : _inventory.getItems())
		{
			if ((item != null) && item.isEquipped() && (item.getItemType() != EtcItemType.ARROW) && (item.getItemType() != EtcItemType.BOLT))
			{
				crystaltype = item.getTemplate().getCrystalType().getLevel();
				
				// Augmentation bonuses work only within the expertise of the character.
				if (item.isAugmented())
				{
					if (crystaltype > (expertiseLevel + _expertisePenaltyBonus))
					{
						item.getAugmentation().removeBonus(this);
					}
					else
					{
						item.getAugmentation().applyBonus(this);
					}
				}
				
				if (crystaltype > expertiseLevel)
				{
					if (item.isWeapon() && (crystaltype > weaponPenalty))
					{
						weaponPenalty = crystaltype;
					}
					else if (crystaltype > armorPenalty)
					{
						armorPenalty = crystaltype;
					}
				}
			}
		}
		
		boolean changed = false;
		
		// calc weapon penalty
		weaponPenalty = weaponPenalty - expertiseLevel - _expertisePenaltyBonus;
		weaponPenalty = Math.clamp(weaponPenalty, 0, 4);
		final int weaponGradePenaltyId = CommonSkill.WEAPON_GRADE_PENALTY.getId();
		if ((_expertiseWeaponPenalty != weaponPenalty) || (getSkillLevel(weaponGradePenaltyId) != weaponPenalty))
		{
			_expertiseWeaponPenalty = weaponPenalty;
			if (_expertiseWeaponPenalty > 0)
			{
				addSkill(SkillData.getInstance().getSkill(weaponGradePenaltyId, _expertiseWeaponPenalty));
			}
			else
			{
				removeSkill(getKnownSkill(weaponGradePenaltyId), false, true);
			}
			
			changed = true;
		}
		
		// calc armor penalty
		armorPenalty = armorPenalty - expertiseLevel - _expertisePenaltyBonus;
		armorPenalty = Math.clamp(armorPenalty, 0, 4);
		final int armorGradePenaltyId = CommonSkill.ARMOR_GRADE_PENALTY.getId();
		if ((_expertiseArmorPenalty != armorPenalty) || (getSkillLevel(armorGradePenaltyId) != armorPenalty))
		{
			_expertiseArmorPenalty = armorPenalty;
			if (_expertiseArmorPenalty > 0)
			{
				addSkill(SkillData.getInstance().getSkill(armorGradePenaltyId, _expertiseArmorPenalty));
			}
			else
			{
				removeSkill(getKnownSkill(armorGradePenaltyId), false, true);
			}
			
			changed = true;
		}
		
		if (changed)
		{
			sendPacket(new EtcStatusUpdate(this));
		}
	}
	
	/**
	 * Equips or unequips an item for the player.<br>
	 * Validates that the item is owned by the player and located in a valid slot.<br>
	 * Handles mana consumption, shot recharging, and event notifications upon equipping.<br>
	 * Updates inventory limits and broadcasts information to other players.
	 * @param item The {@code Item} to be equipped or unequipped.
	 * @param abortAttack Whether to cancel the current attack if true.
	 */
	public void useEquippableItem(Item item, boolean abortAttack)
	{
		// Check if the item is null.
		if (item == null)
		{
			return;
		}
		
		// Check if the item is owned by this player.
		if (item.getOwnerId() != getObjectId())
		{
			return;
		}
		
		// Check if the item is in the inventory.
		final ItemLocation itemLocation = item.getItemLocation();
		if ((itemLocation != ItemLocation.INVENTORY) && (itemLocation != ItemLocation.PAPERDOLL))
		{
			return;
		}
		
		// Equip or unEquip.
		Collection<Item> items = null;
		final boolean isEquiped = item.isEquipped();
		SystemMessage sm = null;
		if (isEquiped)
		{
			final BodyPart bodyPart = BodyPart.fromItem(item);
			if (item.isEnchanted())
			{
				sm = new SystemMessage(SystemMessageId.THE_EQUIPMENT_S1_S2_HAS_BEEN_REMOVED);
				sm.addInt(item.getEnchantLevel());
			}
			else
			{
				sm = new SystemMessage(SystemMessageId.S1_HAS_BEEN_DISARMED);
			}
			
			sm.addItemName(item);
			sendPacket(sm);
			
			// We can't unequip talisman by body slot.
			if (bodyPart == BodyPart.DECO)
			{
				items = _inventory.unEquipItemInSlotAndRecord(item.getLocationSlot());
			}
			else
			{
				items = _inventory.unEquipItemInBodySlotAndRecord(bodyPart);
			}
		}
		else
		{
			items = _inventory.equipItemAndRecord(item);
			if (item.isEquipped())
			{
				final BodyPart bodyPart = item.getTemplate().getBodyPart();
				if (item.isEnchanted())
				{
					sm = new SystemMessage(SystemMessageId.EQUIPPED_S1_S2);
					sm.addInt(item.getEnchantLevel());
				}
				else
				{
					sm = new SystemMessage(SystemMessageId.YOU_HAVE_EQUIPPED_YOUR_S1);
				}
				
				sm.addItemName(item);
				sendPacket(sm);
				
				// Consume mana - will start a task if required; returns if item is not a shadow item.
				item.decreaseMana(false);
				
				if ((bodyPart == BodyPart.R_HAND) || (bodyPart == BodyPart.LR_HAND))
				{
					rechargeShots(true, true);
				}
				
				// Notify to scripts.
				final ItemTemplate itemTemplate = item.getTemplate();
				if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_ITEM_EQUIP, itemTemplate))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnPlayerItemEquip(this, item), itemTemplate);
				}
			}
			else
			{
				sendPacket(SystemMessageId.YOU_DO_NOT_MEET_THE_REQUIRED_CONDITION_TO_EQUIP_THAT_ITEM);
			}
		}
		
		refreshExpertisePenalty();
		broadcastUserInfo();
		
		final InventoryUpdate iu = new InventoryUpdate();
		iu.addItems(items);
		sendInventoryUpdate(iu);
		
		if (abortAttack)
		{
			abortAttack();
		}
	}
	
	/**
	 * Retrieves the total number of player versus player kills.<br>
	 * This value represents the count of opponents defeated in combat.
	 * @return The total number of {@code pvpKills}.
	 */
	public int getPvpKills()
	{
		return _pvpKills;
	}
	
	/**
	 * Updates the total number of player versus player kills.<br>
	 * This method notifies listeners if the value changes.
	 * @param pvpKills The new count of {@code pvpKills} to set.
	 */
	public void setPvpKills(int pvpKills)
	{
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_PVP_CHANGED, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerPvPChanged(this, _pvpKills, pvpKills), this);
		}
		
		_pvpKills = pvpKills;
	}
	
	/**
	 * Retrieves the current fame value of the actor.
	 * @return The current {@code int} fame value.
	 */
	public int getFame()
	{
		return _fame;
	}
	
	/**
	 * Updates the player's fame value.<br>
	 * This method ensures the value stays between 0 and {@code PlayerConfig.MAX_PERSONAL_FAME_POINTS}.<br>
	 * It also triggers an event if the fame value changes.
	 * @param fame The new fame value to set for the player.
	 */
	public void setFame(int fame)
	{
		int newFame = fame;
		if (fame > PlayerConfig.MAX_PERSONAL_FAME_POINTS)
		{
			newFame = PlayerConfig.MAX_PERSONAL_FAME_POINTS;
		}
		else if (fame < 0)
		{
			newFame = 0;
		}
		
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_FAME_CHANGED, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerFameChanged(this, _fame, newFame), this);
		}
		
		_fame = newFame;
	}
	
	/**
	 * Retrieves the character class of the player.<br>
	 * This method fetches the class information from the player template.
	 * @return the {@code PlayerClass} of the current player.
	 */
	public PlayerClass getPlayerClass()
	{
		return getTemplate().getPlayerClass();
	}
	
	/**
	 * Updates the player's class to a new one.<br>
	 * This method handles all logic for class transfers including rewards and notifications.<br>
	 * It also updates the player's stats and skills in the background.
	 * @param id The {@code int} identifier of the new class.
	 */
	public void setPlayerClass(int id)
	{
		if (_subclassLock)
		{
			return;
		}
		
		_subclassLock = true;
		
		try
		{
			if ((_lvlJoinedAcademy != 0) && (_clan != null) && CategoryData.getInstance().isInCategory(CategoryType.THIRD_CLASS_GROUP, id))
			{
				final int reputation;
				if (_lvlJoinedAcademy <= 16)
				{
					reputation = FeatureConfig.JOIN_ACADEMY_MAX_REP_SCORE;
				}
				else if (_lvlJoinedAcademy >= 39)
				{
					reputation = FeatureConfig.JOIN_ACADEMY_MIN_REP_SCORE;
				}
				else
				{
					reputation = FeatureConfig.JOIN_ACADEMY_MAX_REP_SCORE - ((_lvlJoinedAcademy - 16) * 20);
				}
				
				_clan.addReputationScore(reputation);
				setLvlJoinedAcademy(0);
				
				// The graduate leaves the academy; the clan hears of the graduation, not of an expulsion.
				final SystemMessage msg = new SystemMessage(SystemMessageId.CLAN_ACADEMY_MEMBER_S1_HAS_SUCCESSFULLY_COMPLETED_THE_2ND_CLASS_TRANSFER_AND_OBTAINED_S2_CLAN_REPUTATION_POINTS);
				msg.addPcName(this);
				msg.addInt(reputation);
				_clan.broadcastToOnlineMembers(msg);
				_clan.broadcastToOnlineMembers(new PledgeShowMemberListDelete(getName()));
				_clan.removeClanMember(getObjectId(), 0);
				sendPacket(SystemMessageId.CONGRATULATIONS_YOU_WILL_NOW_GRADUATE_FROM_THE_CLAN_ACADEMY_AND_LEAVE_YOUR_CURRENT_CLAN_AS_A_GRADUATE_OF_THE_ACADEMY_YOU_CAN_IMMEDIATELY_JOIN_A_CLAN_AS_A_REGULAR_MEMBER_WITHOUT_BEING_SUBJECT_TO_ANY_PENALTIES);
				
				// receive graduation gift
				_inventory.addItem(ItemProcessType.REWARD, 8181, 1, this, null); // give academy circlet
			}
			
			if (isSubClassActive())
			{
				getSubClasses().get(_classIndex).setPlayerClass(id);
			}
			
			setTarget(this);
			broadcastSkillPacket(new MagicSkillUse(this, 5103, 1, 0, 0), this);
			setClassTemplate(id);
			final PlayerClass playerClass = getPlayerClass();
			if (playerClass.level() == 3)
			{
				sendPacket(SystemMessageId.CONGRATULATIONS_YOU_VE_COMPLETED_YOUR_THIRD_CLASS_TRANSFER_QUEST);
			}
			else
			{
				sendPacket(SystemMessageId.CONGRATULATIONS_YOU_VE_COMPLETED_A_CLASS_TRANSFER);
			}
			
			// Remove class permitted hennas.
			for (int slot = 1; slot < 4; slot++)
			{
				final Henna henna = _hennas.get(slot);
				if ((henna != null) && !henna.isAllowedClass(playerClass))
				{
					_hennas.remove(slot);
				}
			}
			
			// Update class icon in party and clan.
			if (isInParty())
			{
				_party.broadcastPacket(new PartySmallWindowUpdate(this));
			}
			
			if (_clan != null)
			{
				_clan.broadcastToOnlineMembers(new PledgeShowMemberListUpdate(this));
			}
			
			// Add AutoGet skills and normal skills and/or learnByFS depending on configurations.
			rewardSkills();
			
			if (!isGM() && PlayerConfig.DECREASE_SKILL_LEVEL)
			{
				checkPlayerSkills();
			}
		}
		finally
		{
			_subclassLock = false;
			
			ThreadPool.schedule(() ->
			{
				getInventory().applyItemSkills();
				sendSkillList();
			}, 100);
		}
	}
	
	/**
	 * Checks if the class is currently undergoing a change.<br>
	 * This method returns the state of the {@code _subclassLock}.
	 * @return {@code true} if the class is changing, {@code false} otherwise.
	 */
	public boolean isChangingClass()
	{
		return _subclassLock;
	}
	
	/**
	 * Used for AltGameSkillLearn to set a custom skill learning class Id.
	 */
	private PlayerClass _learningClass = getPlayerClass();
	
	/**
	 * Retrieves the current learning class of the player.<br>
	 * This is used to determine which skills the player can currently learn.
	 * @return the {@code PlayerClass} associated with this player.
	 */
	public PlayerClass getLearningClass()
	{
		return _learningClass;
	}
	
	/**
	 * Sets the current learning class for the player.<br>
	 * This updates the {@code _learningClass} field.
	 * @param learningClass The new {@code PlayerClass} to assign.
	 */
	public void setLearningClass(PlayerClass learningClass)
	{
		_learningClass = learningClass;
	}
	
	/**
	 * Retrieves the current experience points of the actor.<br>
	 * This method fetches the value from the {@code PlayerStat} object.
	 * @return The total experience as a {@code long}.
	 */
	public long getExp()
	{
		return getStat().getExp();
	}
	
	/**
	 * Sets the ID of the active enchantment attribute.<br>
	 * This updates the {@code _activeEnchantAttrItemId} field.
	 * @param objectId The unique identifier for the enchantment attribute item.
	 */
	public void setActiveEnchantAttrItemId(int objectId)
	{
		_activeEnchantAttrItemId = objectId;
	}
	
	/**
	 * Retrieves the item ID of the active enchantment attribute.<br>
	 * This value is stored in the {@code _activeEnchantAttrItemId} field.
	 * @return The integer ID of the active enchantment attribute.
	 */
	public int getActiveEnchantAttrItemId()
	{
		return _activeEnchantAttrItemId;
	}
	
	/**
	 * Sets the current active enchant item identifier.<br>
	 * If the provided {@code objectId} is {@code ID_NONE}, it disables enchanting.
	 * @param objectId The unique identifier of the item being enchanted.
	 */
	public void setActiveEnchantItemId(int objectId)
	{
		// If we don't have a Enchant Item, we are not enchanting.
		if (objectId == ID_NONE)
		{
			setActiveEnchantSupportItemId(ID_NONE);
			setActiveEnchantTimestamp(0);
			setEnchanting(false);
		}
		
		_activeEnchantItemId = objectId;
	}
	
	/**
	 * Retrieves the ID of the currently active enchantment.
	 * @return The {@code int} identifier for the active enchantment.
	 */
	public int getActiveEnchantItemId()
	{
		return _activeEnchantItemId;
	}
	
	/**
	 * Sets the unique identifier for the active enchantment support item.<br>
	 * This value is used to track which specific item provides enchantment support.
	 * @param objectId The {@code int} ID of the enchantment support item.
	 */
	public void setActiveEnchantSupportItemId(int objectId)
	{
		_activeEnchantSupportItemId = objectId;
	}
	
	/**
	 * Retrieves the ID of the active enchantment support item.<br>
	 * This value is used to identify which specific item provides current support.
	 * @return The {@code int} ID of the active enchantment support item.
	 */
	public int getActiveEnchantSupportItemId()
	{
		return _activeEnchantSupportItemId;
	}
	
	/**
	 * Retrieves the timestamp of the active enchantment.<br>
	 * This value is used to track when an enchantment was last updated.
	 * @return The {@code long} timestamp of the active enchantment.
	 */
	public long getActiveEnchantTimestamp()
	{
		return _activeEnchantTimestamp;
	}
	
	/**
	 * Sets the timestamp for the active enchantment.<br>
	 * This value is used to track when an enchantment was last updated.
	 * @param value The new timestamp to set for the active enchantment.
	 */
	public void setActiveEnchantTimestamp(long value)
	{
		_activeEnchantTimestamp = value;
	}
	
	/**
	 * Sets whether the player is currently enchanting.<br>
	 * Use {@code true} to enable enchanting status.<br>
	 * Use {@code false} to disable enchanting status.
	 * @param value The boolean state to set for enchanting.
	 */
	public void setEnchanting(boolean value)
	{
		_isEnchanting = value;
	}
	
	/**
	 * Checks if the player is currently in an enchanting state.
	 * @return {@code true} if the player is enchanting, {@code false} otherwise.
	 */
	public boolean isEnchanting()
	{
		return _isEnchanting;
	}
	
	/**
	 * Sets the current fists weapon for the character.<br>
	 * This updates the {@code _fistsWeaponItem} field with the provided item.
	 * @param weaponItem The {@code Weapon} object to be set as the fists weapon.
	 */
	public void setFistsWeaponItem(Weapon weaponItem)
	{
		_fistsWeaponItem = weaponItem;
	}
	
	/**
	 * Retrieves the current fists weapon item.<br>
	 * This method returns the {@code Weapon} object associated with the character's fists.
	 * @return the {@code Weapon} item used as a fists weapon
	 */
	public Weapon getFistsWeaponItem()
	{
		return _fistsWeaponItem;
	}
	
	/**
	 * Retrieves the correct fist weapon based on a character class ID.<br>
	 * This method maps specific ranges of {@code classId} to their corresponding {@code Weapon} templates.<br>
	 * It returns a default weapon if the provided ID does not match any known range.
	 * @param classId The unique identifier for the character class.
	 * @return The {@code Weapon} object associated with the given class.
	 */
	public Weapon findFistsWeaponItem(int classId)
	{
		final Weapon weaponItem;
		
		if ((classId >= 0x00) && (classId <= 0x09))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(246 /* Human Fighter Fist */);
		}
		else if ((classId >= 0x0a) && (classId <= 0x11))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(251 /* Human Mystic Fist */);
		}
		else if ((classId >= 0x12) && (classId <= 0x18))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(244 /* Elven Fighter Fist */);
		}
		else if ((classId >= 0x19) && (classId <= 0x1e))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(249 /* Elven Mystic Fist */);
		}
		else if ((classId >= 0x1f) && (classId <= 0x25))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(245 /* Dark Fighter Fist */);
		}
		else if ((classId >= 0x26) && (classId <= 0x2b))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(250 /* Dark Mystic Fist */);
		}
		else if ((classId >= 0x2c) && (classId <= 0x30))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(248 /* Orc Fighter Fist */);
		}
		else if ((classId >= 0x31) && (classId <= 0x34))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(252 /* Orc Shaman Fist */);
		}
		else if ((classId >= 0x35) && (classId <= 0x39))
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(247 /* Dwarven Fighter Fist */);
		}
		else // Default fist item to avoid NPEs.
		{
			weaponItem = (Weapon) ItemData.getInstance().getTemplate(246 /* Human Fighter Fist */);
		}
		
		return weaponItem;
	}
	
	/**
	 * Updates and grants skills to the player based on current configuration.<br>
	 * This method handles auto-learning, race skills, and special rewards.<br>
	 * It also checks for skill level decreases and item restrictions.
	 */
	public void rewardSkills()
	{
		// Give all normal skills if activated Auto-Learn is activated, included AutoGet skills.
		if (PlayerConfig.AUTO_LEARN_SKILLS)
		{
			giveAvailableSkills(PlayerConfig.AUTO_LEARN_FS_SKILLS, true, PlayerConfig.AUTO_LEARN_SKILLS_WITHOUT_ITEMS);
		}
		else
		{
			giveAvailableAutoGetSkills();
		}
		
		if (PlayerConfig.DECREASE_SKILL_LEVEL && !isGM())
		{
			checkPlayerSkills();
		}
		
		if (FreeMountsConfig.ENABLE_FREE_STRIDER)
		{
			final Skill skill = SkillData.getInstance().getSkill(49991, 1);
			if (skill != null)
			{
				addSkill(skill, false);
			}
		}
		
		if (FreeMountsConfig.ENABLE_FREE_WYVERN)
		{
			final Skill skill = SkillData.getInstance().getSkill(49992, 1);
			if (skill != null)
			{
				addSkill(skill, false);
			}
		}
		
		if (RebirthConfig.REBIRTH_ALLOW_REBIRTH)
		{
			RebirthManager.getInstance().grantRebirthSkills(this);
		}
		
		checkItemRestriction();
		sendSkillList();
	}
	
	/**
	 * Grants temporary skills based on the actor's status.<br>
	 * This includes noble, hero, and clan-related skills.<br>
	 * It also handles rebirth skills and reloads passive effects from equipped items.
	 */
	public void regiveTemporarySkills()
	{
		// Do not call this on enterworld or char load.
		
		// Add noble skills if noble.
		if (_noble)
		{
			setNoble(true);
		}
		
		// Add Hero skills if hero.
		if (_hero)
		{
			setHero(true);
		}
		
		// Add clan skills.
		if (_clan != null)
		{
			_clan.addSkillEffects(this);
			
			if ((_clan.getLevel() >= SiegeManager.getInstance().getSiegeClanMinLevel()) && isClanLeader())
			{
				SiegeManager.getInstance().addSiegeSkills(this);
			}
			
			if (_clan.getCastleId() > 0)
			{
				final Castle castle = CastleManager.getInstance().getCastleByOwner(_clan);
				if (castle != null)
				{
					castle.giveResidentialSkills(this);
				}
			}
			
			if (_clan.getFortId() > 0)
			{
				final Fort fort = FortManager.getInstance().getFortByOwner(_clan);
				if (fort != null)
				{
					fort.giveResidentialSkills(this);
				}
			}
		}
		
		if (RebirthConfig.REBIRTH_ALLOW_REBIRTH)
		{
			RebirthManager.getInstance().grantRebirthSkills(this);
		}
		
		// Reload passive skills from armors / jewels / weapons.
		getInventory().reloadEquippedItems();
		
		// Add Death Penalty Buff Level.
		_deathPenalty.restore();
	}
	
	/**
	 * Calculates and adds all available skills to the player.<br>
	 * This method updates the player's known skills based on their class and configuration.<br>
	 * It also handles automatic learning and shortcut updates if enabled.
	 * @param includeByFs Determines if skills should be included by faction status.
	 * @param includeAutoGet Determines if skills that can be obtained automatically are included.
	 * @param includeRequiredItems Determines if skills requiring specific items are included.
	 * @return The number of new skills learned during this process.
	 */
	public int giveAvailableSkills(boolean includeByFs, boolean includeAutoGet, boolean includeRequiredItems)
	{
		int skillCounter = 0;
		
		// Get available skills.
		final Collection<Skill> skills = SkillTreeData.getInstance().getAllAvailableSkills(this, getPlayerClass(), includeByFs, includeAutoGet, includeRequiredItems);
		final List<Skill> skillsForStore = new ArrayList<>();
		for (Skill skill : skills)
		{
			final int skillId = skill.getId();
			if (getKnownSkill(skillId) == skill)
			{
				continue;
			}
			
			if (getSkillLevel(skillId) == 0)
			{
				skillCounter++;
			}
			
			// Fix when learning toggle skills.
			if (skill.isToggle() && isAffectedBySkill(skillId))
			{
				stopSkillEffects(SkillFinishType.REMOVED, skillId);
			}
			
			addSkill(skill, false);
			skillsForStore.add(skill);
			
			if (PlayerConfig.AUTO_LEARN_SKILLS)
			{
				updateShortcuts(skillId, skill.getLevel());
			}
		}
		
		storeSkills(skillsForStore, -1);
		
		if (PlayerConfig.AUTO_LEARN_SKILLS && (skillCounter > 0))
		{
			sendPacket(new ShortcutInit(this));
			sendMessage("You have learned " + skillCounter + " new skills.");
		}
		
		return skillCounter;
	}
	
	/**
	 * Retrieves and applies all available auto-get skills to the actor.<br>
	 * This method identifies the highest level of each available skill.<br>
	 * It then adds these skills to the actor's current skill set.
	 */
	public void giveAvailableAutoGetSkills()
	{
		// Get available skills.
		final List<SkillLearn> autoGetSkills = SkillTreeData.getInstance().getAvailableAutoGetSkills(this);
		final SkillData st = SkillData.getInstance();
		
		// Keep only the highest available level per skill. When several levels of the same auto-get skill become available at once (e.g. after a level jump),
		// the unordered skill list could otherwise leave a lower level applied, since adding a skill simply overwrites the previous level regardless of value.
		final Map<Integer, SkillLearn> highestLevelById = new HashMap<>();
		for (SkillLearn s : autoGetSkills)
		{
			final int skillId = s.getSkillId();
			final SkillLearn current = highestLevelById.get(skillId);
			if ((current == null) || (s.getSkillLevel() > current.getSkillLevel()))
			{
				highestLevelById.put(skillId, s);
			}
		}
		
		Skill skill;
		for (SkillLearn s : highestLevelById.values())
		{
			skill = st.getSkill(s.getSkillId(), s.getSkillLevel());
			if (skill != null)
			{
				addSkill(skill, true);
			}
			else
			{
				LOGGER.warning("Skipping null auto-get skill for " + this);
			}
		}
	}
	
	/**
	 * Sets the experience points for the character.<br>
	 * The value is clamped to a minimum of {@code 0}.
	 * @param exp The new experience value to set.
	 */
	public void setExp(long exp)
	{
		getStat().setExp(Math.max(0, exp));
	}
	
	/**
	 * Retrieves the race of the player.<br>
	 * This method checks for an original class, active subclasses, or template data.
	 * @return the {@code Race} of the player.
	 */
	@Override
	public Race getRace()
	{
		if (!isSubClassActive())
		{
			return getTemplate().getRace();
		}
		
		return PlayerTemplateData.getInstance().getTemplate(_baseClass).getRace();
	}
	
	/**
	 * Retrieves the current {@code Radar} object.
	 * @return the {@code Radar} instance.
	 */
	public Radar getRadar()
	{
		return _radar;
	}
	
	/* Return true if Hellbound minimap allowed */
	/**
	 * Checks if the player is allowed to use the minimap.
	 * @return {@code true} if the minimap is enabled, {@code false} otherwise.
	 */
	public boolean isMinimapAllowed()
	{
		return _minimapAllowed;
	}
	
	/* Enable or disable minimap on Hellbound */
	/**
	 * Sets whether the player is allowed to use the minimap.<br>
	 * Use {@code true} to enable it or {@code false} to disable it.
	 * @param value The boolean state for minimap permission.
	 */
	public void setMinimapAllowed(boolean value)
	{
		_minimapAllowed = value;
	}
	
	/**
	 * Retrieves the current SP value of the actor.<br>
	 * This method fetches the SP from the {@code PlayerStat} object.
	 * @return The current SP as a {@code long}.
	 */
	public long getSp()
	{
		return getStat().getSp();
	}
	
	/**
	 * Sets the current SP value for the actor.<br>
	 * The value is clamped to a minimum of {@code 0}.
	 * @param sp The new SP value to set.
	 */
	public void setSp(long sp)
	{
		super.getStat().setSp(Math.max(0, sp));
	}
	
	/**
	 * Checks if the player is the lord of a specific castle.<br>
	 * This method verifies if the player leads the clan that owns the castle.
	 * @param castleId The unique identifier of the castle to check.
	 * @return {@code true} if the player is the lord, otherwise {@code false}.
	 */
	public boolean isCastleLord(int castleId)
	{
		// Player has clan and is the clan leader, check the castle info.
		if ((_clan != null) && (_clan.getLeader().getPlayer() == this))
		{
			// If the clan has a castle and it is actually the queried castle, return true.
			final Castle castle = CastleManager.getInstance().getCastleByOwner(_clan);
			if ((castle != null) && (castle == CastleManager.getInstance().getCastleById(castleId)))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Retrieves the unique identifier of the player's clan.
	 * @return The {@code int} ID of the clan.
	 */
	@Override
	public int getClanId()
	{
		return _clanId;
	}
	
	/**
	 * Retrieves the unique identifier for the clan crest.<br>
	 * Returns {@code 0} if the actor is not part of a clan.
	 * @return The integer ID of the clan crest.
	 */
	public int getClanCrestId()
	{
		return _clan != null ? _clan.getCrestId() : 0;
	}
	
	/**
	 * Retrieves the unique identifier for the large clan crest.<br>
	 * This value is only returned if the player belongs to a clan with an active castle or hideout.<br>
	 * If no such location exists, it returns {@code 0}.
	 * @return The {@code int} ID of the large clan crest.
	 */
	public int getClanCrestLargeId()
	{
		if ((_clan != null) && ((_clan.getCastleId() != 0) || (_clan.getHideoutId() != 0)))
		{
			return _clan.getCrestLargeId();
		}
		
		return 0;
	}
	
	/**
	 * Retrieves the expiration time for joining a clan.<br>
	 * This value represents the timestamp when the join permission expires.
	 * @return The expiry time as a {@code long}.
	 */
	public long getClanJoinExpiryTime()
	{
		return _clanJoinExpiryTime;
	}
	
	/**
	 * Sets the expiration time for joining a clan.<br>
	 * This value determines how long a join request remains valid.
	 * @param time The duration in milliseconds until the join request expires.
	 */
	public void setClanJoinExpiryTime(long time)
	{
		_clanJoinExpiryTime = time;
	}
	
	/**
	 * Retrieves the expiration time for clan creation.<br>
	 * This value represents when the ability to create a new clan expires.
	 * @return The expiration time as a {@code long}.
	 */
	public long getClanCreateExpiryTime()
	{
		return _clanCreateExpiryTime;
	}
	
	/**
	 * Sets the expiration time for clan creation.<br>
	 * This value determines how long a player can remain in the process of creating a clan.
	 * @param time The expiration time in milliseconds.
	 */
	public void setClanCreateExpiryTime(long time)
	{
		_clanCreateExpiryTime = time;
	}
	
	/**
	 * Updates the total online time for the player.<br>
	 * This method also resets the start time of the current session to the current system time.
	 * @param time The new online time value in milliseconds.
	 */
	public void setOnlineTime(long time)
	{
		_onlineTime = time;
		_onlineBeginTime = System.currentTimeMillis();
	}
	
	/**
	 * Calculates the total time the player has been online.<br>
	 * This value is returned in milliseconds.
	 * @return The elapsed time since the player logged in as an {@code int}.
	 */
	public int getOnlineTimeMillis()
	{
		return (int) (System.currentTimeMillis() - _onlineBeginTime);
	}
	
	/**
	 * Retrieves the inventory of the player.<br>
	 * This method returns the {@code PlayerInventory} object associated with this character.
	 * @return The {@code PlayerInventory} instance.
	 */
	@Override
	public PlayerInventory getInventory()
	{
		return _inventory;
	}
	
	/**
	 * Removes a specific shortcut from the player's list.<br>
	 * This method uses the provided {@code objectId} to identify which shortcut to delete.
	 * @param objectId The unique identifier of the object to remove from shortcuts.
	 */
	public void removeItemFromShortcut(int objectId)
	{
		_shortcuts.deleteShortcutByObjectId(objectId);
	}
	
	/**
	 * Retrieves the movement type of this player.<br>
	 * A sitting player reports its own stance instead of the base movement.
	 * @return The current {@code MoveType} of the player.
	 */
	@Override
	public MoveType getMoveType()
	{
		if (_waitTypeSitting)
		{
			return MoveType.SITTING;
		}
		
		return super.getMoveType();
	}
	
	/**
	 * Checks if the character is currently in a sitting state.
	 * @return {@code true} if the character is sitting, {@code false} otherwise.
	 */
	public boolean isSitting()
	{
		return _waitTypeSitting;
	}
	
	/**
	 * Sets whether the actor is currently in a sitting state.<br>
	 * This updates the internal {@code _waitTypeSitting} variable.
	 * @param value The boolean value to set for the sitting state.
	 */
	public void setSitting(boolean value)
	{
		if (value)
		{
			// Notify to scripts.
			if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_SIT, this))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnPlayerSit(this), this);
			}
		}
		
		_waitTypeSitting = value;
	}
	
	/**
	 * Retrieves the id of the throne the player sits on.
	 * @return The static object id of the throne, or 0 when the player does not sit on one.
	 */
	public int getThroneId()
	{
		return _throneId;
	}
	
	/**
	 * Sets the throne the player sits on.
	 * @param throneId The static object id of the throne, or 0 when leaving it.
	 */
	public void setThroneId(int throneId)
	{
		_throneId = throneId;
	}
	
	/**
	 * Updates the current sitting status of the actor.<br>
	 * Sets the internal {@code _sittingInProgress} flag to the provided value.
	 * @param value The new sitting state to apply.
	 */
	public void setSittingProgress(boolean value)
	{
		_sittingInProgress = value;
	}
	
	/**
	 * Changes the actor's state to a sitting position.<br>
	 * This method updates the current animation and status of the entity.
	 */
	public void sitDown()
	{
		sitDown(true);
	}
	
	/**
	 * Causes the actor to enter a sitting state.<br>
	 * This method checks if the actor is already sitting or performing restricted actions.<br>
	 * It updates the character status and notifies other players of the change.
	 * @param checkCast Determines whether to prevent sitting while currently casting a spell.
	 */
	public void sitDown(boolean checkCast)
	{
		if (_sittingInProgress)
		{
			return;
		}
		
		if (checkCast && isCastingNow())
		{
			sendMessage("Cannot sit while casting");
			return;
		}
		
		if (_waitTypeSitting || isAttackDisabled() || isOutOfControl() || isImmobilized())
		{
			return;
		}
		
		breakAttack();
		setSitting(true);
		setSittingProgress(true);
		getAI().setIntentionRest();
		broadcastPacket(new ChangeWaitType(this, ChangeWaitType.WT_SITTING));
		
		// Schedule a sit down task to wait for the animation to finish.
		ThreadPool.schedule(new SitDownTask(this), 2500);
	}
	
	/**
	 * Causes the actor to stand up from a sitting position.<br>
	 * This method checks if the actor is currently sitting and eligible to stand.<br>
	 * It updates the wait type and schedules an animation task.
	 */
	public void standUp()
	{
		if (_sittingInProgress)
		{
			return;
		}
		
		if (_waitTypeSitting && !isInStoreMode() && !isAlikeDead())
		{
			_throneId = 0;
			setSittingProgress(true);
			if (getEffectList().isAffected(EffectFlag.RELAXING))
			{
				stopEffects(EffectFlag.RELAXING);
			}
			
			broadcastPacket(new ChangeWaitType(this, ChangeWaitType.WT_STANDING));
			
			// Schedule a stand up task to wait for the animation to finish.
			ThreadPool.schedule(new StandUpTask(this), 2500);
		}
	}
	
	/**
	 * Retrieves the warehouse associated with this player.
	 * @return the {@code PlayerWarehouse} object.
	 */
	public PlayerWarehouse getWarehouse()
	{
		return _warehouse;
	}
	
	/**
	 * Retrieves the freight associated with the player.
	 * @return the {@code PlayerFreight} object.
	 */
	public PlayerFreight getFreight()
	{
		return _freight;
	}
	
	/**
	 * Checks if the player is eligible to receive a refund.<br>
	 * This method verifies that a refund exists and that refunds are enabled in {@code GeneralConfig}.
	 * @return {@code true} if a refund is available, {@code false} otherwise.
	 */
	public boolean hasRefund()
	{
		return (_refund != null) && (_refund.getSize() > 0) && GeneralConfig.ALLOW_REFUND;
	}
	
	/**
	 * Retrieves the {@code PlayerRefund} object for this player.<br>
	 * If the refund object does not exist, it creates a new one.
	 * @return The {@code PlayerRefund} associated with this player.
	 */
	public PlayerRefund getRefund()
	{
		if (_refund == null)
		{
			_refund = new PlayerRefund(this);
		}
		
		return _refund;
	}
	
	/**
	 * Removes the current refund object from the system.<br>
	 * This method deletes the {@code _refund} entity if it exists.<br>
	 * It then sets the {@code _refund} reference to {@code null}.
	 */
	public void clearRefund()
	{
		if (_refund != null)
		{
			_refund.deleteMe();
		}
		
		_refund = null;
	}
	
	/**
	 * Retrieves the current amount of Adena held by the player.<br>
	 * This value is fetched from the {@code Inventory} object.
	 * @return The total amount of Adena as a {@code long}.
	 */
	public long getAdena()
	{
		return _inventory.getAdena();
	}
	
	/**
	 * Retrieves the amount of Ancient Adena held by the player.<br>
	 * This value is fetched from the internal inventory system.
	 * @return the current amount of {@code AncientAdena} as a {@code long}.
	 */
	public long getAncientAdena()
	{
		return _inventory.getAncientAdena();
	}
	
	/**
	 * Adds a specific amount of adena to the player's inventory.<br>
	 * The amount is capped by the maximum allowed limit defined in {@code PlayerConfig}.<br>
	 * It handles sending system messages and updating the client UI based on the result.
	 * @param process The type of process that triggered this adena addition.
	 * @param count The amount of adena to add.
	 * @param reference The object associated with this transaction.
	 * @param sendMessage Whether to send a confirmation or failure message to the player.
	 */
	public void addAdena(ItemProcessType process, long count, WorldObject reference, boolean sendMessage)
	{
		final long currentAdena = _inventory.getAdena();
		final long limitRemaining = PlayerConfig.MAX_ADENA - currentAdena;
		final long amountToAdd = count;
		
		if (count > limitRemaining)
		{
			count = limitRemaining;
		}
		
		if (sendMessage)
		{
			if ((count == 0) && (amountToAdd > 0))
			{
				// Failed adding adena.
				final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_FAILED_TO_EARN_S1_ADENA);
				sm.addLong(amountToAdd);
				sendPacket(sm);
			}
			else
			{
				// Inform player how much adena they received.
				final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S1_ADENA);
				sm.addLong(count);
				sendPacket(sm);
			}
		}
		
		final long adena = _inventory.getAdena();
		if (count > 0)
		{
			_inventory.addAdena(process, count, this, reference);
			
			// Send update packet.
			if (count == adena)
			{
				sendItemList(false);
			}
			else
			{
				final InventoryUpdate iu = new InventoryUpdate();
				iu.addModifiedItem(_inventory.getAdenaInstance());
				sendInventoryUpdate(iu);
			}
		}
		
		// If the player has reached the adena limit, inform them.
		if ((currentAdena == PlayerConfig.MAX_ADENA) && sendMessage)
		{
			sendPacket(SystemMessageId.YOU_HAVE_EXCEEDED_YOUR_OUT_OF_POCKET_ADENA_LIMIT);
		}
	}
	
	/**
	 * Reduces the amount of adena from the player's inventory.<br>
	 * Checks if the player has enough currency before proceeding.<br>
	 * Sends a notification message if requested.
	 * @param process The type of process that is consuming the adena.
	 * @param count The amount of adena to remove.
	 * @param reference The object associated with this transaction.
	 * @param sendMessage Whether to send a confirmation or error message to the player.
	 * @return {@code true} if the reduction was successful, {@code false} otherwise.
	 */
	public boolean reduceAdena(ItemProcessType process, long count, WorldObject reference, boolean sendMessage)
	{
		if (count > _inventory.getAdena())
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_ADENA);
			}
			
			return false;
		}
		
		if (count > 0)
		{
			// The destroyed item is kept, spending the whole stack clears the inventory adena instance.
			final Item adenaItem = _inventory.destroyItemByItemId(process, Inventory.ADENA_ID, count, this, reference);
			if (adenaItem == null)
			{
				return false;
			}
			
			// Send update packet.
			final InventoryUpdate iu = new InventoryUpdate();
			if (adenaItem.getCount() > 0)
			{
				iu.addModifiedItem(adenaItem);
			}
			else
			{
				iu.addRemovedItem(adenaItem);
			}
			
			sendInventoryUpdate(iu);
			
			if (sendMessage)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.S1_ADENA_DISAPPEARED);
				sm.addLong(count);
				sendPacket(sm);
			}
		}
		
		return true;
	}
	
	/**
	 * Adds a specific amount of Ancient Adena to the player's inventory.<br>
	 * This method handles both the internal data update and optional notifications.<br>
	 * If {@code sendMessage} is {@code true}, it sends a system message to the player.<br>
	 * It also triggers an inventory update packet if the count is greater than {@code 0}.
	 * @param process The type of process that triggered this addition.
	 * @param count The amount of Ancient Adena to add.
	 * @param reference The object used as a reference for the transaction.
	 * @param sendMessage Whether to send a system message to the player.
	 */
	public void addAncientAdena(ItemProcessType process, long count, WorldObject reference, boolean sendMessage)
	{
		if (sendMessage)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S2_S1_S);
			sm.addItemName(Inventory.ANCIENT_ADENA_ID);
			sm.addLong(count);
			sendPacket(sm);
		}
		
		if (count <= 0)
		{
			return;
		}
		
		_inventory.addAncientAdena(process, count, this, reference);
		
		final InventoryUpdate iu = new InventoryUpdate();
		iu.addItem(_inventory.getAncientAdenaInstance());
		sendInventoryUpdate(iu);
	}
	
	/**
	 * Reduces the amount of Ancient Adena in the player's inventory.<br>
	 * Checks if the player has enough currency before processing the reduction.<br>
	 * Updates the inventory and sends a notification to the client if required.
	 * @param process The type of process being performed.
	 * @param count The amount of Ancient Adena to remove.
	 * @param reference A reference object for the transaction.
	 * @param sendMessage Whether to send a system message to the player.
	 * @return {@code true} if the reduction was successful, {@code false} otherwise.
	 */
	public boolean reduceAncientAdena(ItemProcessType process, long count, WorldObject reference, boolean sendMessage)
	{
		if (count > _inventory.getAncientAdena())
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_ADENA);
			}
			
			return false;
		}
		
		if (count > 0)
		{
			// Keep the item reference, paying the exact amount destroys the stack.
			final Item ancientAdenaItem = _inventory.getAncientAdenaInstance();
			if (!_inventory.reduceAncientAdena(process, count, this, reference))
			{
				return false;
			}
			
			final InventoryUpdate iu = new InventoryUpdate();
			iu.addItem(ancientAdenaItem);
			sendInventoryUpdate(iu);
			
			if (sendMessage)
			{
				final SystemMessage sm;
				if (count > 1)
				{
					sm = new SystemMessage(SystemMessageId.S2_S1_HAS_DISAPPEARED);
					sm.addItemName(Inventory.ANCIENT_ADENA_ID);
					sm.addLong(count);
				}
				else
				{
					sm = new SystemMessage(SystemMessageId.S1_HAS_DISAPPEARED);
					sm.addItemName(Inventory.ANCIENT_ADENA_ID);
				}
				
				sendPacket(sm);
			}
		}
		
		return true;
	}
	
	/**
	 * Adds an {@code Item} to the inventory based on the specified {@code ItemProcessType}.<br>
	 * This method handles system messages, capacity checks, and special item logic.
	 * @param process The type of process used to add the item.
	 * @param item The {@code Item} object to be added.
	 * @param reference The {@code WorldObject} providing context for the addition.
	 * @param sendMessage Whether to send a notification message to the player.
	 */
	public void addItem(ItemProcessType process, Item item, WorldObject reference, boolean sendMessage)
	{
		final long count = item.getCount();
		if (count > 0)
		{
			// Sends message to client if requested.
			if (sendMessage)
			{
				final SystemMessage sm;
				if (count > 1)
				{
					sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_S2_S1);
					sm.addItemName(item);
					sm.addLong(count);
				}
				else if (item.isEnchanted())
				{
					sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_A_S1_S2);
					sm.addInt(item.getEnchantLevel());
					sm.addItemName(item);
				}
				else
				{
					sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_S1);
					sm.addItemName(item);
				}
				
				sendPacket(sm);
			}
			
			// Add the item to inventory.
			final Item newitem = _inventory.addItem(process, item, this, reference);
			
			// Send inventory update packet.
			final InventoryUpdate playerIU = new InventoryUpdate();
			playerIU.addItem(newitem);
			sendInventoryUpdate(playerIU);
			
			// Update current load as well.
			final StatusUpdate su = new StatusUpdate(this);
			su.addAttribute(StatusUpdate.CUR_LOAD, getCurrentLoad());
			sendPacket(su);
			
			// If over capacity, drop the item.
			if (!isGM() && !_inventory.validateCapacity(0, item.isQuestItem()) && newitem.isDropable() && (!newitem.isStackable() || (newitem.getLastChange() != Item.MODIFIED)))
			{
				dropItem(ItemProcessType.DROP, newitem, null, true, true);
			}
			else if (CursedWeaponsManager.getInstance().isCursed(newitem.getId()))
			{
				CursedWeaponsManager.getInstance().activate(this, newitem);
			}
			
			// Combat Flag
			else if (FortSiegeManager.getInstance().isCombat(item.getId()))
			{
				if (FortSiegeManager.getInstance().activateCombatFlag(this, item))
				{
					final Fort fort = FortManager.getInstance().getFort(this);
					fort.getSiege().announceToPlayer(new SystemMessage(SystemMessageId.C1_HAS_ACQUIRED_THE_FLAG), getName());
				}
			}
			// Territory Ward
			else if ((item.getId() >= 13560) && (item.getId() <= 13568))
			{
				final TerritoryWard ward = TerritoryWarManager.getInstance().getTerritoryWard(item.getId() - 13479);
				if (ward != null)
				{
					ward.activate(this, item);
				}
			}
		}
	}
	
	/**
	 * Adds an item to the player's inventory.<br>
	 * This method handles the logic for processing the addition.
	 * @param process The type of process used to add the item.
	 * @param itemId The unique identifier of the item.
	 * @param count The amount of the item to add.
	 * @param reference A {@code WorldObject} reference for the source or target.
	 * @param sendMessage Whether to send a notification message to the player.
	 * @return The resulting {@code Item} object after addition.
	 */
	public Item addItem(ItemProcessType process, int itemId, long count, WorldObject reference, boolean sendMessage)
	{
		return addItem(process, itemId, count, -1, reference, sendMessage);
	}
	
	/**
	 * Adds an item to the player's inventory based on the provided details.<br>
	 * This method handles messages, auto-use for herbs, and enchantment levels.<br>
	 * If the inventory is full, the item may be dropped on the ground.
	 * @param process The type of process used to add the item.
	 * @param itemId The unique identifier of the item template.
	 * @param count The amount of the item to add.
	 * @param enchantLevel The enchantment level to apply to the new item.
	 * @param reference A reference object for the inventory operation.
	 * @param sendMessage Whether to send a system message to the player upon receiving the item.
	 * @return The created {@code Item} object, or {@code null} if the addition failed.
	 */
	public Item addItem(ItemProcessType process, int itemId, long count, int enchantLevel, WorldObject reference, boolean sendMessage)
	{
		if (count > 0)
		{
			final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
			if (item == null)
			{
				LOGGER.severe("Item doesn't exist so cannot be added. Item ID: " + itemId);
				return null;
			}
			
			// Sends message to client if requested.
			final boolean hasExImmediateEffect = item.hasExImmediateEffect();
			if (sendMessage && ((!isCastingNow() && hasExImmediateEffect) || !hasExImmediateEffect))
			{
				if (count > 1)
				{
					if ((process == ItemProcessType.SWEEP) || (process == ItemProcessType.QUEST))
					{
						final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S2_S1_S);
						sm.addItemName(itemId);
						sm.addLong(count);
						sendPacket(sm);
					}
					else
					{
						final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_S2_S1);
						sm.addItemName(itemId);
						sm.addLong(count);
						sendPacket(sm);
					}
				}
				else if ((process == ItemProcessType.SWEEP) || (process == ItemProcessType.QUEST))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S1);
					sm.addItemName(itemId);
					sendPacket(sm);
				}
				else
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_S1);
					sm.addItemName(itemId);
					sendPacket(sm);
				}
			}
			
			// Auto-use herbs.
			if (hasExImmediateEffect && item.isEtcItem())
			{
				for (SkillHolder skillHolder : item.getSkills())
				{
					SkillCaster.triggerCast(this, null, skillHolder.getSkill(), null, false);
				}
				
				broadcastInfo();
			}
			else
			{
				// Add the item to inventory.
				final Item createdItem = _inventory.addItem(process, itemId, count, this, reference);
				final boolean isStackable = createdItem.isStackable();
				if (enchantLevel > -1)
				{
					createdItem.setEnchantLevel(enchantLevel);
					
					// Update with an InventoryUpdate that has the new enchant value.
					final InventoryUpdate playerIU = new InventoryUpdate();
					if (isStackable && (createdItem.getCount() > count))
					{
						playerIU.addModifiedItem(createdItem);
					}
					else
					{
						playerIU.addNewItem(createdItem);
					}
					
					sendInventoryUpdate(playerIU);
				}
				
				// If over capacity, drop the item.
				final boolean isQuestItem = item.isQuestItem();
				if (!isGM() && !_inventory.validateCapacity(0, isQuestItem) && createdItem.isDropable() && (!isStackable || (createdItem.getLastChange() != Item.MODIFIED)))
				{
					dropItem(ItemProcessType.DROP, createdItem, null, true);
				}
				else if (CursedWeaponsManager.getInstance().isCursed(createdItem.getId()))
				{
					CursedWeaponsManager.getInstance().activate(this, createdItem);
				}
				// Territory Ward
				else if ((createdItem.getId() >= 13560) && (createdItem.getId() <= 13568))
				{
					final TerritoryWard ward = TerritoryWarManager.getInstance().getTerritoryWard(createdItem.getId() - 13479);
					if (ward != null)
					{
						ward.activate(this, createdItem);
					}
				}
				
				return createdItem;
			}
		}
		
		return null;
	}
	
	/**
	 * Adds an item to the specified object.<br>
	 * This method handles the logic for processing the addition.<br>
	 * It can optionally send a message to the player.
	 * @param process The type of process used to add the item.
	 * @param item The {@code ItemHolder} containing the item data.
	 * @param reference The {@code WorldObject} that will receive the item.
	 * @param sendMessage A boolean indicating if a message should be sent.
	 */
	public void addItem(ItemProcessType process, ItemHolder item, WorldObject reference, boolean sendMessage)
	{
		addItem(process, item.getId(), item.getCount(), reference, sendMessage);
	}
	
	/**
	 * Removes an {@code Item} from the world.<br>
	 * This method handles the destruction logic based on the provided process type.
	 * @param process The type of process used to destroy the item.
	 * @param item The {@code Item} object to be removed.
	 * @param reference The {@code WorldObject} that owns or holds the item.
	 * @param sendMessage Whether to send a confirmation message to the player.
	 * @return {@code true} if the item was successfully destroyed, {@code false} otherwise.
	 */
	public boolean destroyItem(ItemProcessType process, Item item, WorldObject reference, boolean sendMessage)
	{
		return destroyItem(process, item, item.getCount(), reference, sendMessage);
	}
	
	/**
	 * Removes a specific quantity of an item from the inventory.<br>
	 * This method handles the removal logic and updates the client.<br>
	 * It returns {@code false} if the item could not be destroyed.
	 * @param process The type of process used to destroy the item.
	 * @param item The {@code Item} object to be removed.
	 * @param count The amount of the item to remove.
	 * @param reference The {@code WorldObject} associated with this action.
	 * @param sendMessage Whether to send a confirmation message to the player.
	 * @return {@code true} if the destruction was successful, {@code false} otherwise.
	 */
	public boolean destroyItem(ItemProcessType process, Item item, long count, WorldObject reference, boolean sendMessage)
	{
		final boolean wasEquipped = item.isEquipped();
		final Item destoyedItem = _inventory.destroyItem(process, item, count, this, reference);
		if (destoyedItem == null)
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.INCORRECT_ITEM_COUNT_2);
			}
			
			return false;
		}
		
		// Send inventory update packet.
		final InventoryUpdate playerIU = new InventoryUpdate();
		playerIU.addItem(destoyedItem);
		sendInventoryUpdate(playerIU);
		
		if (wasEquipped && (destoyedItem.getCount() == 0))
		{
			// The client leaves the item in the paperdoll when the last one is used up, so the full list is sent as well.
			sendItemList(false);
		}
		
		// Update current load as well.
		final StatusUpdate su = new StatusUpdate(this);
		su.addAttribute(StatusUpdate.CUR_LOAD, getCurrentLoad());
		sendPacket(su);
		
		// Sends message to client if requested.
		if (sendMessage)
		{
			final SystemMessage sm;
			if (count > 1)
			{
				sm = new SystemMessage(SystemMessageId.S2_S1_HAS_DISAPPEARED);
				sm.addItemName(destoyedItem);
				sm.addLong(count);
			}
			else
			{
				sm = new SystemMessage(SystemMessageId.S1_HAS_DISAPPEARED);
				sm.addItemName(destoyedItem);
			}
			
			sendPacket(sm);
		}
		
		return true;
	}
	
	/**
	 * Removes a specific quantity of an item from the inventory.<br>
	 * This method checks if the item exists and has enough count before destruction.<br>
	 * It sends an error message to the player if the operation fails due to insufficient quantity.
	 * @param process The type of process used for destroying the item.
	 * @param objectId The unique identifier of the item in the inventory.
	 * @param count The amount of the item to remove.
	 * @param reference The {@code WorldObject} associated with this action.
	 * @param sendMessage Whether to send a system message if the destruction fails.
	 * @return {@code true} if the item was successfully destroyed, {@code false} otherwise.
	 */
	@Override
	public boolean destroyItem(ItemProcessType process, int objectId, long count, WorldObject reference, boolean sendMessage)
	{
		final Item item = _inventory.getItemByObjectId(objectId);
		if ((item == null) || (item.getCount() < count))
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.INCORRECT_ITEM_COUNT_2);
			}
			
			return false;
		}
		
		return destroyItem(process, item, count, reference, sendMessage);
	}
	
	/**
	 * Removes a specific quantity of an item from the inventory.<br>
	 * This method handles both stackable and non-stackable items.<br>
	 * It also manages special cases like Adena currency.<br>
	 * Returns true if the destruction was successful.
	 * @param process The type of process that triggered the destruction.
	 * @param itemId The unique identifier of the item to remove.
	 * @param count The amount of the item to destroy.
	 * @param reference The object used as a reference for the action.
	 * @param sendMessage Whether to notify the player with a system message.
	 * @return {@code true} if the item was successfully removed, {@code false} otherwise.
	 */
	@Override
	public boolean destroyItemByItemId(ItemProcessType process, int itemId, long count, WorldObject reference, boolean sendMessage)
	{
		if (itemId == Inventory.ADENA_ID)
		{
			return reduceAdena(process, count, reference, sendMessage);
		}
		
		final Item item = _inventory.getItemByItemId(itemId);
		if (item == null)
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.INCORRECT_ITEM_COUNT_2);
			}
			
			return false;
		}
		
		final long itemCount = item.isStackable() ? item.getCount() : _inventory.getInventoryItemCount(itemId, -1);
		final long removeCount = count < 0 ? itemCount : count;
		if ((removeCount <= 0) || (itemCount < removeCount) || (_inventory.destroyItemByItemId(process, itemId, removeCount, this, reference) == null))
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.INCORRECT_ITEM_COUNT_2);
			}
			
			return false;
		}
		
		// Send inventory update packet.
		final InventoryUpdate playerIU = new InventoryUpdate();
		playerIU.addItem(item);
		sendInventoryUpdate(playerIU);
		
		// Update current load as well.
		final StatusUpdate su = new StatusUpdate(this);
		su.addAttribute(StatusUpdate.CUR_LOAD, getCurrentLoad());
		sendPacket(su);
		
		// Sends message to client if requested.
		if (sendMessage)
		{
			final SystemMessage sm;
			if (removeCount > 1)
			{
				sm = new SystemMessage(SystemMessageId.S2_S1_HAS_DISAPPEARED);
				sm.addItemName(itemId);
				sm.addLong(removeCount);
			}
			else
			{
				sm = new SystemMessage(SystemMessageId.S1_HAS_DISAPPEARED);
				sm.addItemName(itemId);
			}
			
			sendPacket(sm);
		}
		
		return true;
	}
	
	/**
	 * Transfers an item from the current inventory to a target inventory.<br>
	 * This method validates the source item and handles network updates for both inventories.
	 * @param process The type of transfer process being performed.
	 * @param objectId The unique identifier of the item to move.
	 * @param count The quantity of the item to transfer.
	 * @param target The {@code Inventory} where the item will be moved.
	 * @param reference A {@code WorldObject} used as a reference for the transaction.
	 * @return The resulting {@code Item} after the transfer, or {@code null} if the operation failed.
	 */
	public Item transferItem(ItemProcessType process, int objectId, long count, Inventory target, WorldObject reference)
	{
		final Item oldItem = checkItemManipulation(objectId, count, "transfer");
		if (oldItem == null)
		{
			return null;
		}
		
		final Item newItem = _inventory.transferItem(process, objectId, count, target, this, reference);
		if (newItem == null)
		{
			return null;
		}
		
		// Send inventory update packet.
		final InventoryUpdate playerIU = new InventoryUpdate();
		if ((oldItem.getCount() > 0) && (oldItem != newItem))
		{
			playerIU.addModifiedItem(oldItem);
		}
		else
		{
			playerIU.addRemovedItem(oldItem);
		}
		
		sendInventoryUpdate(playerIU);
		
		// Update current load as well.
		StatusUpdate playerSU = new StatusUpdate(this);
		playerSU.addAttribute(StatusUpdate.CUR_LOAD, getCurrentLoad());
		sendPacket(playerSU);
		
		// Send target update packet.
		if (target instanceof PlayerInventory)
		{
			final Player targetPlayer = ((PlayerInventory) target).getOwner();
			final InventoryUpdate targetIU = new InventoryUpdate();
			if (newItem.getCount() > count)
			{
				targetIU.addModifiedItem(newItem);
			}
			else
			{
				targetIU.addNewItem(newItem);
			}
			
			targetPlayer.sendInventoryUpdate(targetIU);
			
			// Update current load as well.
			playerSU = new StatusUpdate(targetPlayer);
			playerSU.addAttribute(StatusUpdate.CUR_LOAD, targetPlayer.getCurrentLoad());
			targetPlayer.sendPacket(playerSU);
		}
		else if (target instanceof PetInventory)
		{
			final PetInventoryUpdate petIU = new PetInventoryUpdate();
			if (newItem.getCount() > count)
			{
				petIU.addModifiedItem(newItem);
			}
			else
			{
				petIU.addNewItem(newItem);
			}
			
			((PetInventory) target).getOwner().sendPacket(petIU);
		}
		
		return newItem;
	}
	
	/**
	 * Exchanges items based on a specific process and cost.<br>
	 * This method checks for inventory space and weight limits before processing the trade.<br>
	 * It removes the cost item and adds the reward item if successful.
	 * @param process The type of process to perform during the exchange.
	 * @param reference The {@code WorldObject} associated with the transaction.
	 * @param coinId The unique identifier for the currency or item being spent.
	 * @param cost The amount of the cost item to be removed.
	 * @param rewardId The unique identifier for the item to be received.
	 * @param count The quantity of the reward item to be added.
	 * @param sendMessage Whether to send a system message to the player on failure.
	 * @return {@code true} if the exchange was successful, {@code false} otherwise.
	 */
	public boolean exchangeItemsById(ItemProcessType process, WorldObject reference, int coinId, long cost, int rewardId, long count, boolean sendMessage)
	{
		if (!_inventory.validateCapacityByItemId(rewardId, count))
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.YOUR_INVENTORY_IS_FULL);
			}
			
			return false;
		}
		
		if (!_inventory.validateWeightByItemId(rewardId, count))
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.YOU_HAVE_EXCEEDED_THE_WEIGHT_LIMIT);
			}
			
			return false;
		}
		
		if (destroyItemByItemId(process, coinId, cost, reference, sendMessage))
		{
			addItem(process, rewardId, count, reference, sendMessage);
			return true;
		}
		
		return false;
	}
	
	/**
	 * Drops an item from the inventory into the world.<br>
	 * This method handles spawning the item, applying auto-destroy rules, and updating the client.
	 * @param process The type of process used for dropping the item.
	 * @param item The {@code Item} object to be dropped.
	 * @param reference The {@code WorldObject} that serves as a spatial reference for the drop.
	 * @param sendMessage Whether to send a confirmation message to the player.
	 * @param protectItem Whether to apply retail-style drop protection to the item.
	 * @return {@code true} if the item was successfully dropped, {@code false} otherwise.
	 */
	public boolean dropItem(ItemProcessType process, Item item, WorldObject reference, boolean sendMessage, boolean protectItem)
	{
		final Item droppedItem = _inventory.dropItem(process, item, this, reference);
		if (droppedItem == null)
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.INCORRECT_ITEM_COUNT_2);
			}
			
			return false;
		}
		
		droppedItem.dropMe(this, (getX() + Rnd.get(50)) - 25, (getY() + Rnd.get(50)) - 25, getZ() + 20);
		if ((GeneralConfig.AUTODESTROY_ITEM_AFTER > 0) && GeneralConfig.DESTROY_DROPPED_PLAYER_ITEM && !GeneralConfig.LIST_PROTECTED_ITEMS.contains(droppedItem.getId()) && ((droppedItem.isEquipable() && GeneralConfig.DESTROY_EQUIPABLE_PLAYER_ITEM) || !droppedItem.isEquipable()))
		{
			ItemsAutoDestroyTaskManager.getInstance().addItem(droppedItem);
		}
		
		// Protection against auto destroy dropped item.
		if (GeneralConfig.DESTROY_DROPPED_PLAYER_ITEM)
		{
			droppedItem.setProtected(droppedItem.isEquipable() && (!droppedItem.isEquipable() || !GeneralConfig.DESTROY_EQUIPABLE_PLAYER_ITEM));
		}
		else
		{
			droppedItem.setProtected(true);
		}
		
		// Retail drop protection.
		if (protectItem)
		{
			droppedItem.getDropProtection().protect(this);
		}
		
		// Send inventory update packet.
		final InventoryUpdate playerIU = new InventoryUpdate();
		playerIU.addItem(droppedItem);
		sendInventoryUpdate(playerIU);
		
		// Update current load as well.
		final StatusUpdate su = new StatusUpdate(this);
		su.addAttribute(StatusUpdate.CUR_LOAD, getCurrentLoad());
		sendPacket(su);
		
		// Sends message to client if requested.
		if (sendMessage)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_DROPPED_S1);
			sm.addItemName(droppedItem);
			sendPacket(sm);
		}
		
		return true;
	}
	
	/**
	 * Drops an item into the world based on the specified process.<br>
	 * This method handles the logic for placing the item and optionally sending a message.
	 * @param process The type of process used to drop the item.
	 * @param item The {@code Item} object to be dropped.
	 * @param reference The {@code WorldObject} that serves as the reference point.
	 * @param sendMessage A boolean indicating whether a message should be sent to the player.
	 * @return {@code true} if the item was successfully dropped, {@code false} otherwise.
	 */
	public boolean dropItem(ItemProcessType process, Item item, WorldObject reference, boolean sendMessage)
	{
		return dropItem(process, item, reference, sendMessage, false);
	}
	
	/**
	 * Drops an item from the inventory into the game world.<br>
	 * This method handles position placement, auto-destruction logic, and protection status.<br>
	 * It also updates the player's inventory and sends notifications if requested.
	 * @param process The type of process used for dropping the item.
	 * @param objectId The unique identifier of the item to drop.
	 * @param count The quantity of the item to drop.
	 * @param x The X coordinate where the item will land.
	 * @param y The Y coordinate where the item will land.
	 * @param z The Z coordinate where the item will land.
	 * @param reference A reference object used during the drop process.
	 * @param sendMessage Whether to send a system message to the player upon dropping.
	 * @param protectItem Whether to apply specific drop protection to the item.
	 * @return The dropped {@code Item} object, or {@code null} if the drop failed.
	 */
	public Item dropItem(ItemProcessType process, int objectId, long count, int x, int y, int z, WorldObject reference, boolean sendMessage, boolean protectItem)
	{
		final Item invitem = _inventory.getItemByObjectId(objectId);
		final Item item = _inventory.dropItem(process, objectId, count, this, reference);
		if (item == null)
		{
			if (sendMessage)
			{
				sendPacket(SystemMessageId.INCORRECT_ITEM_COUNT_2);
			}
			
			return null;
		}
		
		item.dropMe(this, x, y, z);
		final boolean isEquipable = item.isEquipable();
		if ((GeneralConfig.AUTODESTROY_ITEM_AFTER > 0) && GeneralConfig.DESTROY_DROPPED_PLAYER_ITEM && !GeneralConfig.LIST_PROTECTED_ITEMS.contains(item.getId()) && ((isEquipable && GeneralConfig.DESTROY_EQUIPABLE_PLAYER_ITEM) || !isEquipable))
		{
			ItemsAutoDestroyTaskManager.getInstance().addItem(item);
		}
		
		if (GeneralConfig.DESTROY_DROPPED_PLAYER_ITEM)
		{
			item.setProtected(!(!isEquipable || (isEquipable && GeneralConfig.DESTROY_EQUIPABLE_PLAYER_ITEM)));
		}
		else
		{
			item.setProtected(true);
		}
		
		// Retail drop protection.
		if (protectItem)
		{
			item.getDropProtection().protect(this);
		}
		
		// Send inventory update packet.
		final InventoryUpdate playerIU = new InventoryUpdate();
		playerIU.addItem(invitem);
		sendInventoryUpdate(playerIU);
		
		// Update current load as well.
		final StatusUpdate su = new StatusUpdate(this);
		su.addAttribute(StatusUpdate.CUR_LOAD, getCurrentLoad());
		sendPacket(su);
		
		// Sends message to client if requested.
		if (sendMessage)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_DROPPED_S1);
			sm.addItemName(item);
			sendPacket(sm);
		}
		
		return item;
	}
	
	/**
	 * Validates if an action can be performed on a specific item.<br>
	 * This method checks for ownership, stackability, and current status.<br>
	 * It also prevents actions on active pets, mounts, or items being processed.
	 * @param objectId The unique identifier of the item to check.
	 * @param count The quantity of the item involved in the action.
	 * @param action A string describing the type of action being performed.
	 * @return The {@code Item} if the action is valid, or {@code null} if it fails any checks.
	 */
	public Item checkItemManipulation(int objectId, long count, String action)
	{
		// TODO: if we remove objects that are not visible from the World, we'll have to remove this check
		if (World.findObject(objectId) == null)
		{
			LOGGER.finest(getObjectId() + ": player tried to " + action + " item not available in World");
			return null;
		}
		
		final Item item = _inventory.getItemByObjectId(objectId);
		if ((item == null) || (item.getOwnerId() != getObjectId()))
		{
			LOGGER.finest(getObjectId() + ": player tried to " + action + " item he is not owner of");
			return null;
		}
		
		if ((count < 0) || ((count > 1) && !item.isStackable()))
		{
			LOGGER.finest(getObjectId() + ": player tried to " + action + " item with invalid count: " + count);
			return null;
		}
		
		if (count > item.getCount())
		{
			LOGGER.finest(getObjectId() + ": player tried to " + action + " more items than he owns");
			return null;
		}
		
		// Pet is summoned and not the item that summoned the pet AND not the buggle from strider you're mounting.
		if ((hasSummon() && (_summon.getControlObjectId() == objectId)) || (_mountObjectID == objectId))
		{
			return null;
		}
		
		if (_activeEnchantItemId == objectId)
		{
			return null;
		}
		
		// We cannot put a Weapon with Augmention in WH while casting (Possible Exploit).
		if (item.isAugmented() && isCastingNow())
		{
			return null;
		}
		
		return item;
	}
	
	/**
	 * Checks if the player is currently under spawn protection.<br>
	 * This returns {@code true} if the protection period has not expired.<br>
	 * It compares the current system time against the stored end time.
	 * @return {@code true} if protected, {@code false} otherwise.
	 */
	public boolean isSpawnProtected()
	{
		return (_spawnProtectEndTime != 0) && (_spawnProtectEndTime > System.currentTimeMillis());
	}
	
	/**
	 * Checks if the player is currently protected from teleportation.<br>
	 * This returns {@code true} if the protection period has not expired.<br>
	 * It compares the current system time against the stored end time.
	 * @return {@code true} if the player is still protected, {@code false} otherwise.
	 */
	public boolean isTeleportProtected()
	{
		return (_teleportProtectEndTime != 0) && (_teleportProtectEndTime > System.currentTimeMillis());
	}
	
	/**
	 * Enables or disables the spawn protection for the player.<br>
	 * If {@code true}, it sets a protection period based on the configuration.<br>
	 * If {@code false}, it removes any active protection.
	 * @param protect The boolean value to set the protection status.
	 */
	public void setSpawnProtection(boolean protect)
	{
		_spawnProtectEndTime = protect ? System.currentTimeMillis() + (PlayerConfig.PLAYER_SPAWN_PROTECTION * 1000) : 0;
	}
	
	/**
	 * Enables or disables teleport protection for the player.<br>
	 * If {@code true}, it sets a protection timer based on the configuration.<br>
	 * If {@code false}, it removes any active protection.
	 * @param protect The boolean value to set the protection status.
	 */
	public void setTeleportProtection(boolean protect)
	{
		_teleportProtectEndTime = protect ? System.currentTimeMillis() + (PlayerConfig.PLAYER_TELEPORT_PROTECTION * 1000) : 0;
	}
	
	/**
	 * Sets the expiration time for the recent fake death protection.<br>
	 * If {@code protect} is {@code true}, it calculates a new end time based on configuration.<br>
	 * If {@code protect} is {@code false}, it sets the end time to {@code 0}.
	 * @param protect Determines whether to apply the fake death protection period.
	 */
	public void setRecentFakeDeath(boolean protect)
	{
		_recentFakeDeathEndTime = protect ? GameTimeTaskManager.getInstance().getGameTicks() + (PlayerConfig.PLAYER_FAKEDEATH_UP_PROTECTION * GameTimeTaskManager.TICKS_PER_SECOND) : 0;
	}
	
	/**
	 * Checks if the character is currently in a fake death state.<br>
	 * It compares the last fake death end time against the current game ticks.
	 * @return {@code true} if the fake death period has not ended yet, {@code false} otherwise.
	 */
	public boolean isRecentFakeDeath()
	{
		return _recentFakeDeathEndTime > GameTimeTaskManager.getInstance().getGameTicks();
	}
	
	/**
	 * Checks if the character is currently under a fake death effect.<br>
	 * This method verifies if the {@code EffectFlag.FAKE_DEATH} flag is active.
	 * @return {@code true} if the character is in a fake death state, {@code false} otherwise.
	 */
	public boolean isFakeDeath()
	{
		return _isFakeDeath;
	}
	
	/**
	 * Returns the object ids of the monsters that saw through the current fake death and keep attacking.
	 * @return The live set of monster object ids, refilled each time fake death starts.
	 */
	public Set<Integer> getFakeDeathWatchers()
	{
		return _fakeDeathWatchers;
	}
	
	/**
	 * Checks if the given creature saw through the current fake death of this player.
	 * @param creature The creature to check.
	 * @return {@code true} if this player is faking death and the creature keeps attacking regardless.
	 */
	public boolean isFakeDeathSeenBy(Creature creature)
	{
		return isFakeDeath() && _fakeDeathWatchers.contains(creature.getObjectId());
	}
	
	/**
	 * Sets whether the character is currently in a fake death state.<br>
	 * This flag determines if the player appears dead without actually dying.
	 * @param value The boolean value to set for {@code _isFakeDeath}.
	 */
	public void setFakeDeath(boolean value)
	{
		_isFakeDeath = value;
	}
	
	/**
	 * Checks if the actor is currently in a dead state.<br>
	 * This includes both standard death and fake death states.
	 * @return {@code true} if the actor is dead or faking death, {@code false} otherwise.
	 */
	@Override
	public boolean isAlikeDead()
	{
		return super.isAlikeDead() || _isFakeDeath;
	}
	
	/**
	 * Retrieves the current {@code GameClient} instance.<br>
	 * This method provides access to the client associated with this object.
	 * @return The current {@code GameClient} object.
	 */
	public GameClient getClient()
	{
		return _client;
	}
	
	/**
	 * Sets the {@code GameClient} associated with this actor.<br>
	 * This method also updates the internal IP address if a valid one exists in the provided client.
	 * @param client The {@code GameClient} to assign.
	 */
	public void setClient(GameClient client)
	{
		_client = client;
		if (_client != null)
		{
			final String ip = _client.getIp();
			if (ip != null)
			{
				_ip = ip;
			}
		}
	}
	
	/**
	 * Retrieves the IP address of the current actor.<br>
	 * This method returns the value stored in the internal {@code _ip} field.
	 * @return The IP address as a {@code String}.
	 */
	public String getIPAddress()
	{
		return _ip;
	}
	
	/**
	 * Retrieves the current world position of the skill.<br>
	 * This method returns the {@code Location} where the skill is currently active.
	 * @return the current {@code Location} of the skill.
	 */
	public Location getCurrentSkillWorldPosition()
	{
		return _currentSkillWorldPosition;
	}
	
	/**
	 * Updates the current world position of a skill.<br>
	 * This method stores the {@code Location} provided in the {@code _currentSkillWorldPosition} field.
	 * @param worldPosition The new {@code Location} to set for the skill.
	 */
	public void setCurrentSkillWorldPosition(Location worldPosition)
	{
		_currentSkillWorldPosition = worldPosition;
	}
	
	/**
	 * Activates a specific skill for the actor.<br>
	 * This method updates the internal state to allow the skill to be used.
	 * @param skill The {@code Skill} object to enable.
	 */
	@Override
	public void enableSkill(Skill skill)
	{
		super.enableSkill(skill);
		removeTimeStamp(skill);
	}
	
	/**
	 * Checks if the current CP value requires an update.<br>
	 * It determines if the CP has moved outside of its current update range.<br>
	 * This helps manage how frequently the CP bar is refreshed for the player.
	 * @return {@code true} if the CP needs to be updated, {@code false} otherwise.
	 */
	private boolean needCpUpdate()
	{
		final double currentCp = getCurrentCp();
		if ((currentCp <= 1.0) || (getMaxCp() < MAX_HP_BAR_PX))
		{
			return true;
		}
		
		if ((currentCp <= _cpUpdateDecCheck) || (currentCp >= _cpUpdateIncCheck))
		{
			if (currentCp == getMaxCp())
			{
				_cpUpdateIncCheck = currentCp + 1;
				_cpUpdateDecCheck = currentCp - _cpUpdateInterval;
			}
			else
			{
				final double doubleMulti = currentCp / _cpUpdateInterval;
				int intMulti = (int) doubleMulti;
				_cpUpdateDecCheck = _cpUpdateInterval * (doubleMulti < intMulti ? intMulti - 1 : intMulti);
				_cpUpdateIncCheck = _cpUpdateDecCheck + _cpUpdateInterval;
			}
			
			return true;
		}
		
		return false;
	}
	
	/**
	 * Checks if the current MP value requires an update to the UI bar.<br>
	 * It determines if the mana level has crossed a specific threshold.<br>
	 * This helps optimize how often the mana bar is refreshed for the player.
	 * @return {@code true} if the mana bar needs to be updated, {@code false} otherwise.
	 */
	private boolean needMpUpdate()
	{
		final double currentMp = getCurrentMp();
		if ((currentMp <= 1.0) || (getMaxMp() < MAX_HP_BAR_PX))
		{
			return true;
		}
		
		if ((currentMp <= _mpUpdateDecCheck) || (currentMp >= _mpUpdateIncCheck))
		{
			if (currentMp == getMaxMp())
			{
				_mpUpdateIncCheck = currentMp + 1;
				_mpUpdateDecCheck = currentMp - _mpUpdateInterval;
			}
			else
			{
				final double doubleMulti = currentMp / _mpUpdateInterval;
				int intMulti = (int) doubleMulti;
				_mpUpdateDecCheck = _mpUpdateInterval * (doubleMulti < intMulti ? intMulti - 1 : intMulti);
				_mpUpdateIncCheck = _mpUpdateDecCheck + _mpUpdateInterval;
			}
			
			return true;
		}
		
		return false;
	}
	
	/**
	 * Schedules a task to send the current status updates to other players.<br>
	 * This method sends information like current and maximum HP or MP.<br>
	 * It also notifies party members if specific stats require an update.
	 */
	@Override
	public void broadcastStatusUpdate()
	{
		if (_broadcastStatusUpdateTask == null)
		{
			_broadcastStatusUpdateTask = ThreadPool.schedule(() ->
			{
				final StatusUpdate su = new StatusUpdate(this);
				su.addAttribute(StatusUpdate.MAX_HP, getMaxHp());
				su.addAttribute(StatusUpdate.CUR_HP, (int) getCurrentHp());
				su.addAttribute(StatusUpdate.MAX_MP, getMaxMp());
				su.addAttribute(StatusUpdate.CUR_MP, (int) getCurrentMp());
				su.addAttribute(StatusUpdate.MAX_CP, getMaxCp());
				su.addAttribute(StatusUpdate.CUR_CP, (int) getCurrentCp());
				sendPacket(su);
				
				final boolean needCpUpdate = needCpUpdate();
				final boolean needHpUpdate = needHpUpdate();
				final Party party = getParty();
				
				// Check if a party is in progress and party window update is useful.
				if ((party != null) && (needCpUpdate || needHpUpdate || needMpUpdate()))
				{
					party.broadcastToPartyMembers(this, new PartySmallWindowUpdate(this));
				}
				
				if (_inOlympiadMode && _olympiadStart && (needCpUpdate || needHpUpdate))
				{
					final OlympiadGameTask game = OlympiadGameManager.getInstance().getOlympiadTask(getOlympiadGameId());
					if ((game != null) && game.isBattleStarted())
					{
						game.getZone().broadcastStatusUpdate(this);
					}
				}
				
				// In duel MP updated only with CP or HP.
				if (_isInDuel && (needCpUpdate || needHpUpdate))
				{
					DuelManager.getInstance().broadcastToOppositTeam(this, new ExDuelUpdateUserInfo(this));
				}
				
				_broadcastStatusUpdateTask = null;
			}, 50);
		}
	}
	
	/**
	 * Updates and broadcasts information about the user.<br>
	 * This method calls {@code updateUserInfo()} to refresh local data.<br>
	 * It then calls {@code broadcastCharInfo()} to notify known players.
	 */
	public void broadcastUserInfo()
	{
		// Send user info to the current player.
		updateUserInfo();
		
		// Broadcast char info to known players.
		broadcastCharInfo();
	}
	
	/**
	 * Updates the user information for the current player.<br>
	 * This method sends a {@code UserInfo} packet to the client.
	 */
	public void updateUserInfo()
	{
		sendPacket(new UserInfo(this));
		sendPacket(new ExBrExtraUserInfo(this));
	}
	
	/**
	 * Sends the character information to all nearby players.<br>
	 * This method schedules a task to broadcast {@code CharInfo} packets.<br>
	 * It also updates and synchronizes player relations with visible entities.
	 */
	public void broadcastCharInfo()
	{
		// Client is disconnected.
		if (isOnlineInt() == 0)
		{
			return;
		}
		
		if (_broadcastCharInfoTask == null)
		{
			_broadcastCharInfoTask = ThreadPool.schedule(() ->
			{
				if (!_freeLook)
				{
					final CharInfo charInfo = new CharInfo(this, false);
					charInfo.sendInBroadcast();
					World.forEachVisibleObject(this, Player.class, player ->
					{
						if (isVisibleFor(player))
						{
							if (isInvisible() && isGM())
							{
								player.sendPacket(new CharInfo(this, true));
							}
							else
							{
								player.sendPacket(charInfo);
							}
							
							player.sendPacket(new ExBrExtraUserInfo(this));
							
							// Update relation.
							final int relation = getRelation(player);
							final boolean isAutoAttackable = isAutoAttackable(player);
							final RelationCache oldrelation = getKnownRelations().get(player.getObjectId());
							if ((oldrelation == null) || (oldrelation.getRelation() != relation) || (oldrelation.isAutoAttackable() != isAutoAttackable))
							{
								player.sendPacket(new RelationChanged(this, relation, isAutoAttackable));
								if (hasSummon())
								{
									player.sendPacket(new RelationChanged(_summon, relation, isAutoAttackable));
								}
								
								getKnownRelations().put(player.getObjectId(), new RelationCache(relation, isAutoAttackable));
							}
						}
					});
				}
				
				_broadcastCharInfoTask = null;
			}, 100);
		}
	}
	
	/**
	 * Updates the user information for this player.<br>
	 * Sends a title update packet to all other players.
	 */
	public void broadcastTitleInfo()
	{
		// Send a Server->Client packet UserInfo to this Player.
		updateUserInfo();
		
		// Send a Server->Client packet TitleUpdate to all known players.
		broadcastPacket(new NicknameChanged(this));
	}
	
	/**
	 * Sends a {@code ServerPacket} to all nearby players.<br>
	 * It handles special logic for {@code CharInfo} packets by updating relations.<br>
	 * Only visible objects receive the broadcast.
	 * @param packet The {@code ServerPacket} to be sent to other players.
	 */
	@Override
	public void broadcastPacket(ServerPacket packet)
	{
		packet.sendInBroadcast();
		
		final boolean isCharInfo = packet instanceof CharInfo;
		if (!isCharInfo)
		{
			sendPacket(packet);
		}
		
		World.forEachVisibleObject(this, Player.class, player ->
		{
			if (!isVisibleFor(player))
			{
				return;
			}
			
			player.sendPacket(packet);
			
			if (isCharInfo)
			{
				final int relation = getRelation(player);
				final boolean isAutoAttackable = isAutoAttackable(player);
				final int objectId = player.getObjectId();
				final RelationCache cache = getKnownRelations().get(objectId);
				if ((cache == null) || (cache.getRelation() != relation) || (cache.isAutoAttackable() != isAutoAttackable))
				{
					player.sendPacket(new RelationChanged(this, relation, isAutoAttackable));
					if (hasSummon())
					{
						player.sendPacket(new RelationChanged(_summon, relation, isAutoAttackable));
					}
					
					getKnownRelations().put(objectId, new RelationCache(relation, isAutoAttackable));
				}
			}
		});
	}
	
	/**
	 * Retrieves the unique identifier for the player's ally group.<br>
	 * This method checks if the player belongs to a {@code Clan}.<br>
	 * If no clan exists, it returns 0.
	 * @return The integer ID of the ally group or 0 if none exists.
	 */
	@Override
	public int getAllyId()
	{
		return _clan == null ? 0 : _clan.getAllyId();
	}
	
	/**
	 * Retrieves the unique identifier for the ally crest.<br>
	 * This method checks if the actor has an ally first.<br>
	 * If no ally exists, it returns {@code 0}.<br>
	 * Otherwise, it returns the ID from the {@code _clan} object.
	 * @return The integer ID of the ally crest or {@code 0} if none is found.
	 */
	public int getAllyCrestId()
	{
		return getAllyId() == 0 ? 0 : _clan.getAllyCrestId();
	}
	
	/**
	 * Sends a network packet to the connected client.<br>
	 * This method checks if the {@code _client} is not {@code null} before sending.
	 * @param packet The {@code ServerPacket} to be sent to the client.
	 */
	@Override
	public void sendPacket(ServerPacket packet)
	{
		if (_client != null)
		{
			_client.sendPacket(packet);
		}
	}
	
	/**
	 * Sends a system message to the player.<br>
	 * This method creates a new {@code SystemMessage} using the provided ID.<br>
	 * It then transmits that message to the client.
	 * @param id The unique identifier for the system message to be sent.
	 */
	@Override
	public void sendPacket(SystemMessageId id)
	{
		sendPacket(new SystemMessage(id));
	}
	
	/**
	 * Performs an interaction with the specified {@code Creature}.<br>
	 * If the target is a {@code Player}, it opens the appropriate store menu.<br>
	 * If the target is not a player, it triggers the target's action method.
	 * @param target The {@code Creature} to interact with.
	 */
	public void doInteract(Creature target)
	{
		if (target == null)
		{
			return;
		}
		
		if (target.isPlayer())
		{
			final Player temp = target.asPlayer();
			sendPacket(ActionFailed.STATIC_PACKET);
			
			final PrivateStoreType tempStoreType = temp.getPrivateStoreType();
			if ((tempStoreType == PrivateStoreType.SELL) || (tempStoreType == PrivateStoreType.PACKAGE_SELL))
			{
				sendPacket(new PrivateStoreListSell(this, temp));
			}
			else if (tempStoreType == PrivateStoreType.BUY)
			{
				sendPacket(new PrivateStoreListBuy(this, temp));
			}
			else if (tempStoreType == PrivateStoreType.MANUFACTURE)
			{
				sendPacket(new RecipeShopSellList(this, temp));
			}
		}
		else // _interactTarget=null should never happen but one never knows ^^;
		{
			target.onAction(this);
		}
	}
	
	/**
	 * Automatically handles the looting process for a specific item.<br>
	 * It distributes items to party members if applicable.<br>
	 * Otherwise, it adds the item or adena directly to the inventory.
	 * @param target The {@code Attackable} entity that dropped the loot.
	 * @param itemId The unique identifier of the item to be looted.
	 * @param itemCount The amount of the item to receive.
	 */
	public void doAutoLoot(Attackable target, int itemId, long itemCount)
	{
		if (isInParty() && !ItemData.getInstance().getTemplate(itemId).hasExImmediateEffect())
		{
			_party.distributeItem(this, itemId, itemCount, false, target);
		}
		else if (itemId == Inventory.ADENA_ID)
		{
			addAdena(ItemProcessType.LOOT, itemCount, target, true);
		}
		else
		{
			addItem(ItemProcessType.LOOT, itemId, itemCount, target, true);
		}
	}
	
	/**
	 * Automatically collects an item from a target.<br>
	 * This method handles the logic for picking up loot.
	 * @param target The {@code Attackable} entity that dropped the item.
	 * @param item The {@code ItemHolder} containing the item data to be looted.
	 */
	public void doAutoLoot(Attackable target, ItemHolder item)
	{
		doAutoLoot(target, item.getId(), item.getCount());
	}
	
	/**
	 * Attempts to pick up a {@code WorldObject} from the game world.<br>
	 * This method validates if the object is an item and checks for various restrictions like inventory capacity or trade status.<br>
	 * If successful, it adds the item to the player's inventory and handles special logic such as party distribution or auto-use effects.
	 * @param object The {@code WorldObject} that the player is trying to pick up.
	 */
	@Override
	public void doPickupItem(WorldObject object)
	{
		// Wyvern riders cannot pick up items.
		if (_mountType == MountType.WYVERN)
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		if (isAlikeDead() || _isFakeDeath)
		{
			return;
		}
		
		if (getActiveTradeList() != null)
		{
			sendPacket(SystemMessageId.YOU_CANNOT_PICK_UP_OR_USE_ITEMS_WHILE_TRADING);
			sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		// Set the AI Intention to IDLE.
		getAI().setIntentionIdle();
		
		// Check if the WorldObject to pick up is a Item.
		if (!object.isItem())
		{
			// Do not try to pickup anything that is not an item :)
			LOGGER.warning(this + " trying to pickup wrong target." + getTarget());
			return;
		}
		
		final Item target = (Item) object;
		sendPacket(new StopMove(this));
		SystemMessage smsg = null;
		synchronized (target)
		{
			// Check if the target to pick up is visible.
			if (!target.isSpawned())
			{
				// Send a Server->Client packet ActionFailed to this Player.
				sendPacket(ActionFailed.STATIC_PACKET);
				return;
			}
			
			if (!target.getDropProtection().tryPickUp(this))
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				smsg = new SystemMessage(SystemMessageId.YOU_HAVE_FAILED_TO_PICK_UP_S1);
				smsg.addItemName(target);
				sendPacket(smsg);
				return;
			}
			
			if (((isInParty() && (_party.getDistributionType() == PartyDistributionType.FINDERS_KEEPERS)) || !isInParty()) && !_inventory.validateCapacity(target))
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.YOUR_INVENTORY_IS_FULL);
				return;
			}
			
			// The bag has to carry the weight as well, not only the slot.
			if (((isInParty() && (_party.getDistributionType() == PartyDistributionType.FINDERS_KEEPERS)) || !isInParty()) && !_inventory.validateWeight(target.getTemplate().getWeight() * target.getCount()))
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.YOU_HAVE_EXCEEDED_THE_WEIGHT_LIMIT);
				return;
			}
			
			if (isInvisible() && !isGM())
			{
				return;
			}
			
			final int ownerId = target.getOwnerId();
			final int objectId = getObjectId();
			final int targetId = target.getId();
			if ((ownerId != 0) && (ownerId != objectId) && !isInLooterParty(ownerId))
			{
				if (targetId == Inventory.ADENA_ID)
				{
					smsg = new SystemMessage(SystemMessageId.YOU_HAVE_FAILED_TO_PICK_UP_S1_ADENA);
					smsg.addLong(target.getCount());
				}
				else
				{
					final long targetCount = target.getCount();
					if (targetCount > 1)
					{
						smsg = new SystemMessage(SystemMessageId.YOU_HAVE_FAILED_TO_PICK_UP_S2_S1_S);
						smsg.addItemName(target);
						smsg.addLong(targetCount);
					}
					else
					{
						smsg = new SystemMessage(SystemMessageId.YOU_HAVE_FAILED_TO_PICK_UP_S1);
						smsg.addItemName(target);
					}
				}
				
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(smsg);
				return;
			}
			
			// You can pickup only 1 combat flag.
			if (FortSiegeManager.getInstance().isCombat(targetId) && !FortSiegeManager.getInstance().checkIfCanPickup(this))
			{
				return;
			}
			
			if ((target.getItemLootShedule() != null) && ((ownerId == objectId) || isInLooterParty(ownerId)))
			{
				target.resetOwnerTimer();
			}
			
			// Remove the Item from the world and send server->client GetItem packets.
			target.pickupMe(this);
			if (GeneralConfig.SAVE_DROPPED_ITEM)
			{
				ItemsOnGroundManager.getInstance().removeObject(target);
			}
		}
		
		// Auto use herbs - pick up.
		final int targetId = target.getId();
		if (target.getTemplate().hasExImmediateEffect())
		{
			final IItemHandler handler = ItemHandler.getInstance().getHandler(target.getEtcItem());
			if (handler != null)
			{
				handler.onItemUse(this, target, false);
			}
			else
			{
				LOGGER.warning("No item handler registered for item ID: " + targetId + ".");
			}
			
			ItemManager.destroyItem(ItemProcessType.NONE, target, this, null);
		}
		// Cursed Weapons are not distributed.
		else if (CursedWeaponsManager.getInstance().isCursed(targetId))
		{
			addItem(ItemProcessType.PICKUP, target, null, true);
		}
		else if (FortSiegeManager.getInstance().isCombat(targetId))
		{
			addItem(ItemProcessType.PICKUP, target, null, true);
		}
		else
		{
			// If item is instance of ArmorType or WeaponType broadcast an "Attention" system message.
			final ItemType itemType = target.getItemType();
			if ((itemType instanceof ArmorType) || (itemType instanceof WeaponType))
			{
				if (target.isEnchanted())
				{
					smsg = new SystemMessage(SystemMessageId.ATTENTION_C1_HAS_PICKED_UP_S2_S3);
					smsg.addPcName(this);
					smsg.addInt(target.getEnchantLevel());
				}
				else
				{
					smsg = new SystemMessage(SystemMessageId.ATTENTION_C1_HAS_PICKED_UP_S2);
					smsg.addPcName(this);
				}
				
				smsg.addItemName(targetId);
				broadcastPacket(smsg);
			}
			
			// Check if a Party is in progress.
			if (isInParty())
			{
				_party.distributeItem(this, target);
			}
			else if ((targetId == Inventory.ADENA_ID) && (_inventory.getAdenaInstance() != null))
			{
				addAdena(ItemProcessType.PICKUP, target.getCount(), null, true);
				ItemManager.destroyItem(ItemProcessType.PICKUP, target, this, null);
			}
			else
			{
				addItem(ItemProcessType.PICKUP, target, null, true);
				
				// Auto-Equip arrows/bolts if player has a bow/crossbow and player picks up arrows/bolts.
				final Item weapon = _inventory.getPaperdollItem(Inventory.PAPERDOLL_RHAND);
				if (weapon != null)
				{
					final EtcItem etcItem = target.getEtcItem();
					if (etcItem != null)
					{
						final EtcItemType etcItemType = etcItem.getItemType();
						if ((weapon.getItemType() == WeaponType.BOW) && (etcItemType == EtcItemType.ARROW))
						{
							checkAndEquipArrows();
						}
						else if ((weapon.getItemType() == WeaponType.CROSSBOW) && (etcItemType == EtcItemType.BOLT))
						{
							checkAndEquipBolts();
						}
					}
				}
			}
		}
	}
	
	/**
	 * Executes an attack against a specific {@code Creature}.<br>
	 * This method updates the internal state of the actor after the attack.<br>
	 * It also checks if the target is a fake player to update PvP status.
	 * @param target The {@code Creature} that will be attacked.
	 */
	@Override
	public void doAutoAttack(Creature target)
	{
		// Wyvern riders cannot attack monsters.
		if ((_mountType == MountType.WYVERN) && target.isMonster())
		{
			getAI().setIntentionActive();
			sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		super.doAutoAttack(target);
		setRecentFakeDeath(false);
		if (target.isFakePlayer() && !FakePlayersConfig.FAKE_PLAYER_AUTO_ATTACKABLE)
		{
			updatePvPStatus();
		}
	}
	
	/**
	 * Executes the casting logic for a specific skill.<br>
	 * This method calls the parent class cast logic and resets the fake death status.
	 * @param skill The {@code Skill} object to be cast.
	 */
	@Override
	public void doCast(Skill skill)
	{
		super.doCast(skill);
		setRecentFakeDeath(false);
	}
	
	/**
	 * Checks if the player is allowed to open a private store.<br>
	 * This method validates distance requirements and various status conditions.<br>
	 * It ensures the player is not in an invalid state like casting or riding a mount.
	 * @return {@code true} if the player can open a store, {@code false} otherwise.
	 */
	public boolean canOpenPrivateStore()
	{
		if ((PrivateStoreRangeConfig.SHOP_MIN_RANGE_FROM_NPC > 0) || (PrivateStoreRangeConfig.SHOP_MIN_RANGE_FROM_PLAYER > 0))
		{
			if (World.getFirstVisibleObject(this, Creature.class, creature -> (creature.getMinShopDistance() > 0) && LocationUtil.checkIfInRange(creature.getMinShopDistance(), this, creature, true)) != null)
			{
				sendPacket(new SystemMessage(SystemMessageId.YOU_CANNOT_OPEN_A_PRIVATE_STORE_HERE));
				return false;
			}
		}
		
		return !isAlikeDead() && !_inOlympiadMode && !isMounted() && !isInsideZone(ZoneId.NO_STORE) && !isCastingNow();
	}
	
	/**
	 * Retrieves the minimum distance for a shop based on the current sitting state.<br>
	 * It returns {@code PrivateStoreRangeConfig.SHOP_MIN_RANGE_FROM_PLAYER} if the actor is waiting to sit.<br>
	 * Otherwise, it returns {@code 0}.
	 * @return The minimum shop distance as an {@code int}.
	 */
	@Override
	public int getMinShopDistance()
	{
		return _waitTypeSitting ? PrivateStoreRangeConfig.SHOP_MIN_RANGE_FROM_PLAYER : 0;
	}
	
	/**
	 * Attempts to open a private buy store for the player.<br>
	 * Checks if the player is allowed to open a store based on their current state.<br>
	 * If successful, it sets the store type and sends the necessary packets.<br>
	 * If unsuccessful, it sends an error message or a failure packet.
	 */
	public void tryOpenPrivateBuyStore()
	{
		// Player shouldn't be able to set stores if he/she is alike dead (dead or fake death).
		if (canOpenPrivateStore())
		{
			if ((_privateStoreType == PrivateStoreType.BUY) || (_privateStoreType == PrivateStoreType.BUY_MANAGE))
			{
				setPrivateStoreType(PrivateStoreType.NONE);
			}
			
			if (_privateStoreType == PrivateStoreType.NONE)
			{
				if (_waitTypeSitting)
				{
					standUp();
				}
				
				setPrivateStoreType(PrivateStoreType.BUY_MANAGE);
				sendPacket(new PrivateStoreManageListBuy(this));
			}
		}
		else
		{
			if (isInsideZone(ZoneId.NO_STORE))
			{
				sendPacket(SystemMessageId.YOU_CANNOT_OPEN_A_PRIVATE_STORE_HERE);
			}
			
			sendPacket(ActionFailed.STATIC_PACKET);
		}
	}
	
	/**
	 * Attempts to open a private sell store for the player.<br>
	 * This method checks if the player is allowed to open a store based on their current state.<br>
	 * It handles switching between different store types and manages character animations.
	 * @param isPackageSale Determines if the store should be opened as a package sale.
	 */
	public void tryOpenPrivateSellStore(boolean isPackageSale)
	{
		// Player shouldn't be able to set stores if he/she is alike dead (dead or fake death).
		if (canOpenPrivateStore())
		{
			final PrivateStoreType currentStoreType = _privateStoreType;
			if ((currentStoreType == PrivateStoreType.SELL) || (currentStoreType == PrivateStoreType.SELL_MANAGE) || (currentStoreType == PrivateStoreType.PACKAGE_SELL))
			{
				setPrivateStoreType(PrivateStoreType.NONE);
			}
			
			if (_privateStoreType == PrivateStoreType.NONE)
			{
				if (_waitTypeSitting)
				{
					standUp();
				}
				
				setPrivateStoreType(PrivateStoreType.SELL_MANAGE);
				sendPacket(new PrivateStoreManageListSell(this, isPackageSale));
			}
		}
		else
		{
			if ((_privateStoreType != PrivateStoreType.NONE) && !isAlikeDead())
			{
				setPrivateStoreType(PrivateStoreType.NONE);
				if (_waitTypeSitting)
				{
					standUp();
				}
				return;
			}
			
			if (isInsideZone(ZoneId.NO_STORE))
			{
				sendPacket(SystemMessageId.YOU_CANNOT_OPEN_A_PRIVATE_STORE_HERE);
			}
			
			sendPacket(ActionFailed.STATIC_PACKET);
		}
	}
	
	/**
	 * Retrieves the current multi-sell container.<br>
	 * This method returns the {@code PreparedListContainer} associated with the player.
	 * @return the current {@code PreparedListContainer}
	 */
	public PreparedListContainer getMultiSell()
	{
		return _currentMultiSell;
	}
	
	/**
	 * Sets the current multi-sell container for the player.<br>
	 * This method updates the {@code _currentMultiSell} field with the provided list.
	 * @param list The {@code PreparedListContainer} to set as the current multi-sell list.
	 */
	public void setMultiSell(PreparedListContainer list)
	{
		_currentMultiSell = list;
	}
	
	/**
	 * Checks if the player is currently in a transformation state.<br>
	 * This returns {@code true} if a transformation exists and it is not a stance.
	 * @return {@code true} if the player is transformed, {@code false} otherwise.
	 */
	@Override
	public boolean isTransformed()
	{
		final Transform transform = getTransformation();
		return (transform != null) && !transform.isStance();
	}
	
	/**
	 * Checks if the player is currently in a stance.<br>
	 * This method verifies if the current transformation exists and its stance status is active.
	 * @return {@code true} if the player is in a stance, {@code false} otherwise.
	 */
	public boolean isInStance()
	{
		final Transform transform = getTransformation();
		return (transform != null) && transform.isStance();
	}
	
	/**
	 * Retrieves the unique identifier of the current transformation.<br>
	 * Returns {@code 0} if the player is not currently transformed.
	 * @return The transformation ID or {@code 0}.
	 */
	@Override
	public int getTransformationId()
	{
		return isTransformed() ? getTransformation().getId() : 0;
	}
	
	/**
	 * Retrieves the display ID of the current transformation.<br>
	 * Returns {@code 0} if the player is not transformed.
	 * @return The transformation display ID or {@code 0}.
	 */
	@Override
	public int getTransformationDisplayId()
	{
		return isTransformed() ? getTransformation().getDisplayId() : 0;
	}
	
	/**
	 * Sets the current target for this actor.<br>
	 * This method validates if the {@code worldObject} is reachable, visible, and valid to be targeted.<br>
	 * It handles status listener registration and sends necessary packets to update the client.
	 * @param worldObject The {@code WorldObject} to set as the new target.
	 */
	@Override
	public void setTarget(WorldObject worldObject)
	{
		WorldObject newTarget = worldObject;
		if (newTarget != null)
		{
			final boolean isInParty = newTarget.isPlayer() && isInParty() && _party.containsPlayer(newTarget.asPlayer());
			
			// Prevents /target exploiting.
			if (!isInParty && (Math.abs(newTarget.getZ() - getZ()) > 3000))
			{
				newTarget = null;
			}
			
			// Check if the new target is visible.
			if ((newTarget != null) && !isInParty && !newTarget.isSpawned())
			{
				newTarget = null;
			}
			
			// Vehicles cannot be targeted.
			if (!isGM() && (newTarget instanceof Vehicle))
			{
				newTarget = null;
			}
		}
		
		// Get the current target.
		final WorldObject oldTarget = getTarget();
		if (oldTarget != null)
		{
			if (oldTarget.equals(newTarget)) // no target change?
			{
				// Validate location of the target.
				if ((newTarget != null) && (newTarget.getObjectId() != getObjectId()))
				{
					sendPacket(new ValidateLocation(newTarget));
				}
				return;
			}
			
			// Remove the target from the status listener.
			oldTarget.removeStatusListener(this);
		}
		
		if ((newTarget != null) && newTarget.isCreature())
		{
			final Creature target = newTarget.asCreature();
			
			// Validate location of the new target.
			final int objectId = newTarget.getObjectId();
			final int myObjectId = getObjectId();
			if (objectId != myObjectId)
			{
				sendPacket(new ValidateLocation(target));
			}
			
			// Show the client his new target.
			sendPacket(new MyTargetSelected(this, target));
			
			// Register target to listen for hp changes.
			target.addStatusListener(this);
			
			// Send max/current hp.
			final StatusUpdate su = new StatusUpdate(target);
			su.addAttribute(StatusUpdate.MAX_HP, target.getMaxHp());
			su.addAttribute(StatusUpdate.CUR_HP, (int) target.getCurrentHp());
			sendPacket(su);
			
			// To others the new target, and not yourself!
			World.broadcastToVisiblePlayers(this, new TargetSelected(myObjectId, objectId, getX(), getY(), getZ()));
		}
		
		// Target was removed?
		if ((newTarget == null) && (getTarget() != null))
		{
			broadcastPacket(new TargetUnselected(this));
		}
		
		// Target the new WorldObject (add the target to the Player _target, _knownObject and Player to _KnownObject of the WorldObject).
		super.setTarget(newTarget);
	}
	
	/**
	 * Retrieves the item currently equipped in the right hand.<br>
	 * This method looks up the specific slot in the {@code Inventory}.
	 * @return the {@code Item} object located in the right hand slot, or {@code null} if empty.
	 */
	@Override
	public Item getActiveWeaponInstance()
	{
		return _inventory.getPaperdollItem(Inventory.PAPERDOLL_RHAND);
	}
	
	/**
	 * Retrieves the current active weapon item.<br>
	 * If no weapon is equipped, it returns the default fists weapon.
	 * @return The {@code Weapon} template of the currently held weapon or the fists weapon.
	 */
	@Override
	public Weapon getActiveWeaponItem()
	{
		final Item weapon = getActiveWeaponInstance();
		return weapon == null ? _fistsWeaponItem : (Weapon) weapon.getTemplate();
	}
	
	/**
	 * Retrieves the chest armor item from the player's inventory.<br>
	 * This method looks specifically at the {@code PAPERDOLL_CHEST} slot.
	 * @return the {@code Item} located in the chest armor slot, or {@code null} if empty.
	 */
	public Item getChestArmorInstance()
	{
		return _inventory.getPaperdollItem(Inventory.PAPERDOLL_CHEST);
	}
	
	/**
	 * Retrieves the armor item currently equipped on the legs.<br>
	 * This method looks up the specific slot in the {@code Inventory}.
	 * @return The {@code Item} object for the leg armor, or {@code null} if empty.
	 */
	public Item getLegsArmorInstance()
	{
		return _inventory.getPaperdollItem(Inventory.PAPERDOLL_LEGS);
	}
	
	/**
	 * Retrieves the template of the chest armor currently worn by the actor.<br>
	 * This method returns {@code null} if no chest armor is equipped.
	 * @return The {@code Armor} template of the active chest piece, or {@code null}.
	 */
	public Armor getActiveChestArmorItem()
	{
		final Item armor = getChestArmorInstance();
		return armor == null ? null : (Armor) armor.getTemplate();
	}
	
	/**
	 * Retrieves the {@code Armor} template for the current leg armor.<br>
	 * This method returns {@code null} if no leg armor is equipped.
	 * @return The {@code Armor} template of the active leg armor, or {@code null}.
	 */
	public Armor getActiveLegsArmorItem()
	{
		final Item legs = getLegsArmorInstance();
		return legs == null ? null : (Armor) legs.getTemplate();
	}
	
	/**
	 * Checks if the character is currently wearing heavy armor.<br>
	 * This method verifies both chest and leg armor types.<br>
	 * It also checks for full body armor pieces.
	 * @return {@code true} if the character is wearing heavy armor, {@code false} otherwise.
	 */
	public boolean isWearingHeavyArmor()
	{
		final Item legs = getLegsArmorInstance();
		final Item armor = getChestArmorInstance();
		if ((armor != null) && (legs != null) && (legs.getItemType() == ArmorType.HEAVY) && (armor.getItemType() == ArmorType.HEAVY))
		{
			return true;
		}
		
		if ((armor != null) && (getInventory().getPaperdollItem(Inventory.PAPERDOLL_CHEST).getTemplate().getBodyPart() == BodyPart.FULL_ARMOR) && (armor.getItemType() == ArmorType.HEAVY))
		{
			return true;
		}
		
		return false;
	}
	
	/**
	 * Checks if the character is currently wearing light armor.<br>
	 * This method verifies both chest and leg armor types.<br>
	 * It also considers the body part of the equipped item.
	 * @return {@code true} if the character is wearing light armor, {@code false} otherwise.
	 */
	public boolean isWearingLightArmor()
	{
		final Item legs = getLegsArmorInstance();
		final Item armor = getChestArmorInstance();
		if ((armor != null) && (legs != null) && (legs.getItemType() == ArmorType.LIGHT) && (armor.getItemType() == ArmorType.LIGHT))
		{
			return true;
		}
		
		if ((armor != null) && (_inventory.getPaperdollItem(Inventory.PAPERDOLL_CHEST).getTemplate().getBodyPart() == BodyPart.FULL_ARMOR) && (armor.getItemType() == ArmorType.LIGHT))
		{
			return true;
		}
		
		return false;
	}
	
	/**
	 * Checks if the character is currently wearing magic armor.<br>
	 * This method verifies both chest and leg armor types.<br>
	 * It also checks for full body armor pieces.
	 * @return {@code true} if magic armor is detected, {@code false} otherwise.
	 */
	public boolean isWearingMagicArmor()
	{
		final Item legs = getLegsArmorInstance();
		final Item armor = getChestArmorInstance();
		if ((armor != null) && (legs != null) && (legs.getItemType() == ArmorType.MAGIC) && (armor.getItemType() == ArmorType.MAGIC))
		{
			return true;
		}
		
		if ((armor != null) && (_inventory.getPaperdollItem(Inventory.PAPERDOLL_CHEST).getTemplate().getBodyPart() == BodyPart.FULL_ARMOR) && (armor.getItemType() == ArmorType.MAGIC))
		{
			return true;
		}
		
		return false;
	}
	
	/**
	 * Checks if the character is currently married.
	 * @return {@code true} if the character is married, {@code false} otherwise.
	 */
	public boolean isMarried()
	{
		return _married;
	}
	
	/**
	 * Updates the marital status of the actor.<br>
	 * Sets the internal {@code _married} flag to the provided value.
	 * @param value The new marital status to set.
	 */
	public void setMarried(boolean value)
	{
		_married = value;
	}
	
	/**
	 * Checks if the current actor has an active engage request.
	 * @return {@code true} if there is an engage request, {@code false} otherwise.
	 */
	public boolean isEngageRequest()
	{
		return _engagerequest;
	}
	
	/**
	 * Updates the engagement request status and ID.<br>
	 * This method sets the internal state for a specific player's engagement.
	 * @param state The new boolean state of the engagement request.
	 * @param playerid The unique identifier for the player involved in the request.
	 */
	public void setEngageRequest(boolean state, int playerid)
	{
		_engagerequest = state;
		_engageid = playerid;
	}
	
	/**
	 * Updates the marriage request status.<br>
	 * Sets the {@code _marryrequest} field to the specified boolean value.
	 * @param value The new status for the marriage request.
	 */
	public void setMarryRequest(boolean value)
	{
		_marryrequest = value;
	}
	
	/**
	 * Checks if there is a pending marriage request.
	 * @return {@code true} if a marriage request exists, {@code false} otherwise.
	 */
	public boolean isMarryRequest()
	{
		return _marryrequest;
	}
	
	/**
	 * Updates the marriage acceptance status.<br>
	 * Sets the internal {@code _marryaccepted} flag to the provided value.
	 * @param value The new status to set as {@code true} or {@code false}.
	 */
	public void setMarryAccepted(boolean value)
	{
		_marryaccepted = value;
	}
	
	/**
	 * Checks if the marriage proposal has been accepted.<br>
	 * Returns {@code true} if the status is accepted.<br>
	 * Returns {@code false} otherwise.
	 * @return a boolean indicating the acceptance status.
	 */
	public boolean isMarryAccepted()
	{
		return _marryaccepted;
	}
	
	/**
	 * Retrieves the unique engagement identifier for this actor.
	 * @return The current {@code int} value of the engage ID.
	 */
	public int getEngageId()
	{
		return _engageid;
	}
	
	/**
	 * Retrieves the unique identifier of the partner.
	 * @return the {@code int} ID of the partner.
	 */
	public int getPartnerId()
	{
		return _partnerId;
	}
	
	/**
	 * Sets the unique identifier for the partner.<br>
	 * This value is stored in the {@code _partnerId} field.
	 * @param partnerid The unique ID of the partner to assign.
	 */
	public void setPartnerId(int partnerid)
	{
		_partnerId = partnerid;
	}
	
	/**
	 * Retrieves the unique identifier for the player's couple. <br>
	 * This value identifies which couple a character belongs to.
	 * @return The {@code int} ID of the couple.
	 */
	public int getCoupleId()
	{
		return _coupleId;
	}
	
	/**
	 * Sets the unique identifier for a couple.<br>
	 * This value is stored in the {@code _coupleId} field.
	 * @param coupleId The unique ID of the couple to assign.
	 */
	public void setCoupleId(int coupleId)
	{
		_coupleId = coupleId;
	}
	
	/**
	 * Processes the response to an engagement request.<br>
	 * This method updates the request status and notifies the target player.
	 * @param answer The response value where {@code 1} means accepted and any other value means denied.
	 */
	public void engageAnswer(int answer)
	{
		if (!_engagerequest || (_engageid == 0))
		{
			return;
		}
		
		final Player ptarget = World.getPlayer(_engageid);
		setEngageRequest(false, 0);
		if (ptarget != null)
		{
			if (answer == 1)
			{
				CoupleManager.getInstance().createCouple(ptarget, Player.this);
				ptarget.sendMessage("Request to Engage has been >ACCEPTED<");
			}
			else
			{
				ptarget.sendMessage("Request to Engage has been >DENIED<!");
			}
		}
	}
	
	/**
	 * Retrieves the item currently equipped in the left hand.<br>
	 * This method looks up the item from the {@code Paperdoll} slot.
	 * @return the {@code Item} object in the left hand, or {@code null} if empty.
	 */
	@Override
	public Item getSecondaryWeaponInstance()
	{
		return _inventory.getPaperdollItem(Inventory.PAPERDOLL_LHAND);
	}
	
	/**
	 * Retrieves the template of the item equipped in the left hand.<br>
	 * This method checks the paperdoll for an item at the {@code PAPERDOLL_LHAND} slot.<br>
	 * It returns {@code null} if no item is equipped.
	 * @return The {@code ItemTemplate} of the left-hand item, or {@code null}.
	 */
	@Override
	public ItemTemplate getSecondaryWeaponItem()
	{
		final Item item = _inventory.getPaperdollItem(Inventory.PAPERDOLL_LHAND);
		return item != null ? item.getTemplate() : null;
	}
	
	/**
	 * Handles the logic for when a {@code Creature} dies.<br>
	 * This method processes rewards, announcements, and status updates based on the killer.<br>
	 * It also handles item drops, pet deactivation, and reputation changes.
	 * @param killer The {@code Creature} that caused the death.
	 * @return {@code true} if the death was processed successfully, {@code false} otherwise.
	 */
	@Override
	public boolean doDie(Creature killer)
	{
		// Kill the Player.
		if (!super.doDie(killer))
		{
			return false;
		}
		
		if (isMounted())
		{
			stopFeed();
		}
		
		// synchronized (this)
		// {
		if (_isFakeDeath)
		{
			stopFakeDeath(true);
		}
		
		// }
		
		AerialCleftManager.getInstance().onKill(killer, this);
		
		final KrateiArena arena = getKrateiArena();
		if (arena != null)
		{
			arena.setRespawnTask(this);
			if ((killer != null) && killer.isPlayable())
			{
				final Player player = killer.asPlayer();
				if (player != null)
				{
					final KrateiArena killerArena = player.getKrateiArena();
					if (killerArena != null)
					{
						killerArena.addPoints(player, true);
					}
				}
			}
		}
		
		if (killer != null)
		{
			final Player pk = killer.asPlayer();
			final boolean fpcKill = killer.isFakePlayer();
			if ((pk != null) || fpcKill)
			{
				if ((getParty() != null) && (getParty().getUCState() instanceof UCTeam))
				{
					((UCTeam) getParty().getUCState()).onKill(this, pk);
				}
				
				if (pk != null)
				{
					if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_PVP_KILL, this))
					{
						EventDispatcher.getInstance().notifyEventAsync(new OnPlayerPvPKill(pk, this), this);
					}
					
					// pvp/pk item rewards
					if (!(PvpRewardItemConfig.DISABLE_REWARDS_IN_INSTANCES && (getInstanceId() != 0)) && //
						!(PvpRewardItemConfig.DISABLE_REWARDS_IN_PVP_ZONES && isInsideZone(ZoneId.PVP)))
					{
						// pvp
						if (PvpRewardItemConfig.REWARD_PVP_ITEM && (_pvpFlag != 0))
						{
							pk.addItem(ItemProcessType.REWARD, PvpRewardItemConfig.REWARD_PVP_ITEM_ID, PvpRewardItemConfig.REWARD_PVP_ITEM_AMOUNT, this, PvpRewardItemConfig.REWARD_PVP_ITEM_MESSAGE);
						}
						
						// pk
						if (PvpRewardItemConfig.REWARD_PK_ITEM && (_pvpFlag == 0))
						{
							pk.addItem(ItemProcessType.REWARD, PvpRewardItemConfig.REWARD_PK_ITEM_ID, PvpRewardItemConfig.REWARD_PK_ITEM_AMOUNT, this, PvpRewardItemConfig.REWARD_PK_ITEM_MESSAGE);
						}
					}
				}
				
				// announce pvp/pk
				if (PvpAnnounceConfig.ANNOUNCE_PK_PVP && (((pk != null) && !pk.isGM()) || fpcKill))
				{
					String msg = "";
					if (_pvpFlag == 0)
					{
						msg = PvpAnnounceConfig.ANNOUNCE_PK_MSG.replace("$killer", pk != null ? pk.getName() : killer.getName()).replace("$target", getName());
						if (PvpAnnounceConfig.ANNOUNCE_PK_PVP_NORMAL_MESSAGE)
						{
							final SystemMessage sm = new SystemMessage(SystemMessageId.S1);
							sm.addString(msg);
							World.broadcastToAllOnlinePlayers(sm);
						}
						else
						{
							World.broadcastToAllOnlinePlayers(msg, false);
						}
					}
					else if (_pvpFlag != 0)
					{
						msg = PvpAnnounceConfig.ANNOUNCE_PVP_MSG.replace("$killer", killer.getName()).replace("$target", getName());
						if (PvpAnnounceConfig.ANNOUNCE_PK_PVP_NORMAL_MESSAGE)
						{
							final SystemMessage sm = new SystemMessage(SystemMessageId.S1);
							sm.addString(msg);
							World.broadcastToAllOnlinePlayers(sm);
						}
						else
						{
							World.broadcastToAllOnlinePlayers(msg, false);
						}
					}
				}
				
				if (fpcKill && FakePlayersConfig.FAKE_PLAYER_KILL_KARMA && (_pvpFlag == 0) && (getKarma() <= 0))
				{
					killer.setKarma(killer.getKarma() + 150);
					killer.broadcastInfo();
				}
			}
			
			broadcastStatusUpdate();
			
			// Clear resurrect xp calculation.
			setExpBeforeDeath(0);
			
			// Issues drop of Cursed Weapon.
			if (isCursedWeaponEquipped())
			{
				CursedWeaponsManager.getInstance().drop(_cursedWeaponEquippedId, killer);
			}
			else if (_combatFlagEquippedId)
			{
				// TODO: Fort siege during TW??
				if (TerritoryWarManager.getInstance().isTWInProgress())
				{
					TerritoryWarManager.getInstance().dropCombatFlag(this, true, false);
				}
				else
				{
					final Fort fort = FortManager.getInstance().getFort(this);
					if (fort != null)
					{
						FortSiegeManager.getInstance().dropCombatFlag(this, fort.getResidenceId());
					}
					else
					{
						final BodyPart bodyPart = BodyPart.fromItem(_inventory.getItemByItemId(9819));
						_inventory.unEquipItemInBodySlot(bodyPart);
						destroyItem(ItemProcessType.DESTROY, _inventory.getItemByItemId(9819), null, true);
					}
				}
			}
			else
			{
				final boolean insidePvpZone = isInsideZone(ZoneId.PVP);
				final boolean insideSiegeZone = isInsideZone(ZoneId.SIEGE);
				if ((pk == null) || !pk.isCursedWeaponEquipped())
				{
					// Only-PvE areas and, when enabled, peace zones (towns): no item drop and no XP loss on death.
					final boolean peaceZoneNoPenalty = PlayerConfig.PEACE_ZONE_DEATH_NO_PENALTY && isInsideZone(ZoneId.PEACE);
					if (!isInsideZone(ZoneId.ONLY_PVE) && !peaceZoneNoPenalty)
					{
						onDieDropItem(killer); // Check if any item should be dropped.
					}
					
					// Clan reputation changes for mutual clan war kills outside PvP zones and for siege kills.
					if (!insidePvpZone || insideSiegeZone)
					{
						if ((pk != null) && (pk.getClan() != null) && (getClan() != null) && !isAcademyMember() && !(pk.isAcademyMember()))
						{
							if ((_clan.isAtWarWith(pk.getClanId()) && pk.getClan().isAtWarWith(_clan.getId())) || (isInSiege() && pk.isInSiege()))
							{
								if (AntiFeedManager.getInstance().check(killer, this))
								{
									// When your reputation score is 0 or below, the other clan cannot acquire any reputation points.
									if (_clan.getReputationScore() > 0)
									{
										pk.getClan().addReputationScore(FeatureConfig.REPUTATION_SCORE_PER_KILL);
									}
									
									// when the opposing sides reputation score is 0 or below, your clans reputation score does not decrease
									if (pk.getClan().getReputationScore() > 0)
									{
										_clan.takeReputationScore(FeatureConfig.REPUTATION_SCORE_PER_KILL);
									}
								}
							}
						}
					}
					
					// Should not penalize player when lucky, in a non siege PvP zone, has advent blessing or is in an event.
					if (PlayerConfig.PLAYER_DELEVEL && !isLucky() && (insideSiegeZone || !insidePvpZone) && !_nevitSystem.isAdventBlessingActive() && !isOnEvent() && !isInsideZone(ZoneId.ONLY_PVE) && !peaceZoneNoPenalty)
					{
						calculateDeathExpPenalty(killer, isAtWarWith(pk) || (insideSiegeZone && isInSiege())); // Unregistered characters get the normal loss.
					}
				}
			}
		}
		
		// Unsummon Cubics
		if (!_cubics.isEmpty())
		{
			for (Cubic cubic : _cubics.getCubics().values())
			{
				cubic.stopAction();
				cubic.cancelDisappear();
			}
			
			_cubics.clear();
			_cubics.clearOrder();
		}
		
		if (isChannelized())
		{
			getSkillChannelized().abortChannelization();
		}
		
		if (isInParty() && _party.isInDimensionalRift())
		{
			_party.getDimensionalRift().getDeadMemberList().add(this);
		}
		
		if (_agathionId != 0)
		{
			setAgathionId(0);
		}
		
		// calculate death penalty buff
		_deathPenalty.calculate(killer);
		
		if (hasSummon())
		{
			if (_summon.isBetrayed())
			{
				sendPacket(SystemMessageId.YOUR_PET_SERVITOR_IS_UNRESPONSIVE_AND_WILL_NOT_OBEY_ANY_ORDERS);
			}
			
			_summon.cancelAction();
		}
		
		stopRentPet();
		stopWaterTask();
		
		AntiFeedManager.getInstance().setLastDeathTime(getObjectId());
		
		// FIXME: Karma reduction tempfix.
		final int karma = getKarma();
		if (karma > 0) // && (killer instanceof GuardInstance))
		{
			setKarma(karma < 200 ? 0 : (int) (karma - (karma / 4)));
		}
		
		if (PlayerConfig.DISCONNECT_AFTER_DEATH)
		{
			DecayTaskManager.getInstance().add(this);
		}
		
		return true;
	}
	
	/**
	 * Handles the logic for dropping items when a creature dies.<br>
	 * Checks if the death was caused by a player and determines drop rates based on karma or NPC status.<br>
	 * Filters out non-droppable items such as quest items or shadow items before processing drops.
	 * @param killer The {@code Creature} that killed the entity.
	 */
	private void onDieDropItem(Creature killer)
	{
		if (isOnEvent() || (killer == null))
		{
			return;
		}
		
		final Player pk = killer.asPlayer();
		final int karma = getKarma();
		if ((karma <= 0) && (pk != null) && (pk.getClan() != null) && (getClan() != null) && (pk.getClan().isAtWarWith(_clanId)
		
		// || _clan.isAtWarWith(killer.asPlayer().getClanId())
		))
		{
			return;
		}
		
		// Only chaotic players drop items during sieges, at a quarter of the normal rate.
		final boolean insideSiegeZone = isInsideZone(ZoneId.SIEGE);
		if (insideSiegeZone && (karma <= 0))
		{
			return;
		}
		
		if ((!isInsideZone(ZoneId.PVP) || (pk == null) || insideSiegeZone) && (!isGM() || PvpConfig.KARMA_DROP_GM))
		{
			boolean isKarmaDrop = false;
			final boolean isKillerNpc = killer instanceof Npc;
			final int pkLimit = PvpConfig.KARMA_PK_LIMIT;
			int dropEquip = 0;
			int dropEquipWeapon = 0;
			int dropItem = 0;
			int dropLimit = 0;
			int dropPercent = 0;
			if ((karma > 0) && (_pkKills >= pkLimit))
			{
				isKarmaDrop = true;
				dropPercent = RatesConfig.KARMA_RATE_DROP;
				dropEquip = RatesConfig.KARMA_RATE_DROP_EQUIP;
				dropEquipWeapon = RatesConfig.KARMA_RATE_DROP_EQUIP_WEAPON;
				dropItem = RatesConfig.KARMA_RATE_DROP_ITEM;
				dropLimit = RatesConfig.KARMA_DROP_LIMIT;
			}
			else if (isKillerNpc && (getLevel() > 4) && !isFestivalParticipant())
			{
				dropPercent = RatesConfig.PLAYER_RATE_DROP;
				dropEquip = RatesConfig.PLAYER_RATE_DROP_EQUIP;
				dropEquipWeapon = RatesConfig.PLAYER_RATE_DROP_EQUIP_WEAPON;
				dropItem = RatesConfig.PLAYER_RATE_DROP_ITEM;
				dropLimit = RatesConfig.PLAYER_DROP_LIMIT;
			}
			
			if ((dropPercent > 0) && (Rnd.get(100) < (insideSiegeZone ? dropPercent / 4 : dropPercent)))
			{
				int dropCount = 0;
				int itemDropPercent = 0;
				for (Item itemDrop : _inventory.getItems())
				{
					// Don't drop
					if (itemDrop.isShadowItem() || // do not drop Shadow Items
						itemDrop.isTimeLimitedItem() || // do not drop Time Limited Items
						!itemDrop.isDropable() || (itemDrop.getId() == Inventory.ADENA_ID) || // Adena
						(itemDrop.getTemplate().getType2() == ItemTemplate.TYPE2_QUEST) || // Quest Items
						(hasSummon() && (_summon.getControlObjectId() == itemDrop.getId())) || // Control Item of active pet
						(Arrays.binarySearch(PvpConfig.KARMA_LIST_NONDROPPABLE_ITEMS, itemDrop.getId()) >= 0) || // Item listed in the non droppable item list
						(Arrays.binarySearch(PvpConfig.KARMA_LIST_NONDROPPABLE_PET_ITEMS, itemDrop.getId()) >= 0 // Item listed in the non droppable pet item list
						))
					{
						continue;
					}
					
					if (itemDrop.isEquipped())
					{
						// Set proper chance according to Item type of equipped Item.
						itemDropPercent = itemDrop.getTemplate().getType2() == ItemTemplate.TYPE2_WEAPON ? dropEquipWeapon : dropEquip;
					}
					else
					{
						itemDropPercent = dropItem; // Item in inventory
					}
					
					// NOTE: Each time an item is dropped, the chance of another item being dropped gets lesser (dropCount * 2)
					if (Rnd.get(100) < itemDropPercent)
					{
						if (itemDrop.isEquipped())
						{
							_inventory.unEquipItemInSlot(itemDrop.getLocationSlot());
						}
						
						dropItem(ItemProcessType.DEATH, itemDrop, killer, true);
						sendItemList(false);
						
						if (isKarmaDrop)
						{
							LOGGER.warning(getName() + " has karma and dropped id = " + itemDrop.getId() + ", count = " + itemDrop.getCount());
						}
						else
						{
							LOGGER.warning(getName() + " dropped id = " + itemDrop.getId() + ", count = " + itemDrop.getCount());
						}
						
						if (++dropCount >= dropLimit)
						{
							break;
						}
					}
				}
			}
		}
	}
	
	/**
	 * Updates the player's PvP and PK statistics after a kill.<br>
	 * This method checks for specific conditions like siege zones, PvP flags, and clan wars.<br>
	 * It determines whether to award a PvP kill or adjust karma based on faction settings.
	 * @param target The {@code Creature} that was killed.
	 */
	public void onKillUpdatePvPKarma(Creature target)
	{
		if ((target == null) || !target.isPlayable())
		{
			return;
		}
		
		// Avoid nulls && check if player != killedPlayer.
		final Player killedPlayer = target.asPlayer();
		if ((killedPlayer == null) || (killedPlayer == this))
		{
			return;
		}
		
		// Cursed weapons progress.
		if (isCursedWeaponEquipped() && target.isPlayer())
		{
			CursedWeaponsManager.getInstance().increaseKills(_cursedWeaponEquippedId);
			return;
		}
		
		// Olympiad support
		if (isInOlympiadMode() || killedPlayer.isInOlympiadMode())
		{
			return;
		}
		
		// Duel support
		if (isInDuel() && killedPlayer.isInDuel())
		{
			return;
		}
		
		// If both players are in SIEGE zone, or are siege enemies outside the battlefield, just increase siege kills/deaths.
		if (target.isPlayer() && ((isInsideZone(ZoneId.SIEGE) && killedPlayer.isInsideZone(ZoneId.SIEGE)) || isSiegeEnemy(killedPlayer)))
		{
			if (!isSiegeFriend(killedPlayer))
			{
				final Clan targetClan = killedPlayer.getClan();
				if ((_clan != null) && (targetClan != null))
				{
					_clan.addSiegeKill();
					targetClan.addSiegeDeath();
				}
			}
			return;
		}
		
		// Do nothing when in PVP zone.
		if (isInsideZone(ZoneId.PVP) || target.isInsideZone(ZoneId.PVP))
		{
			return;
		}
		
		// Check if it's pvp.
		if (checkIfPvP(target) && (killedPlayer.getPvpFlag() != 0))
		{
			increasePvpKills(target);
		}
		else
		{
			// Target player doesn't have pvp flag set.
			// check about wars
			final Clan killedPlayerClan = killedPlayer.getClan();
			final Clan myClan = getClan();
			if ((killedPlayerClan != null) && (myClan != null) && myClan.isAtWarWith(killedPlayer.getClanId()) && killedPlayerClan.isAtWarWith(getClanId()) && (killedPlayer.getPledgeType() != Clan.SUBUNIT_ACADEMY) && (getPledgeType() != Clan.SUBUNIT_ACADEMY))
			{
				// 'Both way war' -> 'PvP Kill'.
				increasePvpKills(target);
				return;
			}
			
			// 'No war' or 'One way war' -> 'Normal PK'.
			if (killedPlayer.getKarma() > 0) // Target player has karma.
			{
				if (PvpConfig.KARMA_AWARD_PK_KILL)
				{
					increasePvpKills(target);
				}
			}
			else if (killedPlayer.getPvpFlag() == 0) // Target player doesn't have karma.
			{
				if (FactionSystemConfig.FACTION_SYSTEM_ENABLED)
				{
					if ((_isGood && killedPlayer.isGood()) || (_isEvil && killedPlayer.isEvil()))
					{
						increasePkKillsAndKarma(target);
					}
				}
				else
				{
					increasePkKillsAndKarma(target);
				}
				
				checkItemRestriction(); // Unequip adventurer items
			}
		}
	}
	
	/**
	 * Increases the player's PvP kill count.<br>
	 * This method checks if the {@code target} is a player.<br>
	 * It also verifies the kill with the {@code AntiFeedManager}.<br>
	 * If successful, it updates the title and sends a new user info packet.
	 * @param target The {@code Creature} that was killed.
	 */
	public void increasePvpKills(Creature target)
	{
		if (target.isPlayer() && AntiFeedManager.getInstance().check(this, target))
		{
			setPvpKills(_pvpKills + 1);
			updatePvpTitleAndColor(true);
			
			// Send a Server->Client UserInfo packet to attacker with its Karma and PK Counter.
			updateUserInfo();
		}
	}
	
	/**
	 * Updates the player's karma and PK kill count based on a target.<br>
	 * This method checks if the {@code target} is playable before proceeding.<br>
	 * It calculates new karma using {@code Formulas.calculateKarmaGain}.<br>
	 * If the {@code target} is a player, it increments the {@code _pkKills} count.<br>
	 * Finally, it refreshes the user information UI.
	 * @param target The creature that was killed or interacted with.
	 */
	public void increasePkKillsAndKarma(Creature target)
	{
		// Only playables can increase karma/pk.
		if ((target == null) || !target.isPlayable())
		{
			return;
		}
		
		// Calculate new karma. (calculate karma before incrase pk count!).
		setKarma(getKarma() + Formulas.calculateKarmaGain(_pkKills, target.isSummon()));
		
		// PK Points are increased only if you kill a player.
		if (target.isPlayer())
		{
			setPkKills(_pkKills + 1);
		}
		
		// Update player's UI.
		updateUserInfo();
	}
	
	/**
	 * Updates the player title and name color based on their total PvP kills.<br>
	 * This method checks if the PvP color system is enabled and the faction system is disabled.<br>
	 * It applies specific titles and colors defined in {@code PvpTitleColorConfig}.
	 * @param broadcastInfo If {@code true}, it broadcasts the new title information to other players.
	 */
	public void updatePvpTitleAndColor(boolean broadcastInfo)
	{
		if (PvpTitleColorConfig.PVP_COLOR_SYSTEM_ENABLED && !FactionSystemConfig.FACTION_SYSTEM_ENABLED) // Faction system uses title colors.
		{
			if ((_pvpKills >= PvpTitleColorConfig.PVP_AMOUNT1) && (_pvpKills < PvpTitleColorConfig.PVP_AMOUNT2))
			{
				setTitle("\u00AE " + PvpTitleColorConfig.TITLE_FOR_PVP_AMOUNT1 + " \u00AE");
				_appearance.setTitleColor(PvpTitleColorConfig.NAME_COLOR_FOR_PVP_AMOUNT1);
			}
			else if ((_pvpKills >= PvpTitleColorConfig.PVP_AMOUNT2) && (_pvpKills < PvpTitleColorConfig.PVP_AMOUNT3))
			{
				setTitle("\u00AE " + PvpTitleColorConfig.TITLE_FOR_PVP_AMOUNT2 + " \u00AE");
				_appearance.setTitleColor(PvpTitleColorConfig.NAME_COLOR_FOR_PVP_AMOUNT2);
			}
			else if ((_pvpKills >= PvpTitleColorConfig.PVP_AMOUNT3) && (_pvpKills < PvpTitleColorConfig.PVP_AMOUNT4))
			{
				setTitle("\u00AE " + PvpTitleColorConfig.TITLE_FOR_PVP_AMOUNT3 + " \u00AE");
				_appearance.setTitleColor(PvpTitleColorConfig.NAME_COLOR_FOR_PVP_AMOUNT3);
			}
			else if ((_pvpKills >= PvpTitleColorConfig.PVP_AMOUNT4) && (_pvpKills < PvpTitleColorConfig.PVP_AMOUNT5))
			{
				setTitle("\u00AE " + PvpTitleColorConfig.TITLE_FOR_PVP_AMOUNT4 + " \u00AE");
				_appearance.setTitleColor(PvpTitleColorConfig.NAME_COLOR_FOR_PVP_AMOUNT4);
			}
			else if (_pvpKills >= PvpTitleColorConfig.PVP_AMOUNT5)
			{
				setTitle("\u00AE " + PvpTitleColorConfig.TITLE_FOR_PVP_AMOUNT5 + " \u00AE");
				_appearance.setTitleColor(PvpTitleColorConfig.NAME_COLOR_FOR_PVP_AMOUNT5);
			}
			
			if (broadcastInfo)
			{
				broadcastTitleInfo();
			}
		}
	}
	
	/**
	 * Updates the current PvP status of the player.<br>
	 * This method checks if the player is in a {@code ZoneId.PVP} zone.<br>
	 * If not, it sets the next expiration time based on {@code PvpConfig.PVP_NORMAL_TIME}.<br>
	 * It also starts the PvP flag if it is currently set to {@code 0}.
	 */
	public void updatePvPStatus()
	{
		if (isInsideZone(ZoneId.PVP))
		{
			return;
		}
		
		setPvpFlagLasts(System.currentTimeMillis() + PvpConfig.PVP_NORMAL_TIME);
		if (_pvpFlag == 0)
		{
			startPvPFlag();
		}
	}
	
	/**
	 * Updates the {@code PvP} status for a specific creature.<br>
	 * This method checks if the target is eligible for {@code PvP} based on zone, faction, and duel status.<br>
	 * If valid, it sets the expiration time and starts the {@code PvP} flag if it is currently inactive.
	 * @param target The {@code Creature} to update.
	 */
	public void updatePvPStatus(Creature target)
	{
		final Player targetPlayer = target.asPlayer();
		if (targetPlayer == null)
		{
			return;
		}
		
		if (this == targetPlayer)
		{
			return;
		}
		
		if (FactionSystemConfig.FACTION_SYSTEM_ENABLED && target.isPlayer() && ((isGood() && targetPlayer.isEvil()) || (isEvil() && targetPlayer.isGood())))
		{
			return;
		}
		
		if (_isInDuel && (targetPlayer.getDuelId() == getDuelId()))
		{
			return;
		}
		
		if ((!isInsideZone(ZoneId.PVP) || !target.isInsideZone(ZoneId.PVP)) && (targetPlayer.getKarma() == 0))
		{
			if (checkIfPvP(targetPlayer))
			{
				setPvpFlagLasts(System.currentTimeMillis() + PvpConfig.PVP_PVP_TIME);
			}
			else
			{
				setPvpFlagLasts(System.currentTimeMillis() + PvpConfig.PVP_NORMAL_TIME);
			}
			
			if (_pvpFlag == 0)
			{
				startPvPFlag();
			}
		}
	}
	
	/**
	 * Checks if the player currently has the lucky status.<br>
	 * This returns {@code true} if the level is 9 or lower and the character has the {@code LUCKY} skill effect.
	 * @return {@code true} if the conditions are met, {@code false} otherwise.
	 */
	public boolean isLucky()
	{
		return (getLevel() <= 9) && isAffectedBySkill(CommonSkill.LUCKY.getId());
	}
	
	/**
	 * Restores a portion of the experience lost after death.<br>
	 * This method calculates the difference between current and previous experience.<br>
	 * It then adds a percentage of that difference back to the player's stats.
	 * @param restorePercent The percentage of lost experience to recover.
	 */
	public void restoreExp(double restorePercent)
	{
		if (_expBeforeDeath > 0)
		{
			// Restore the specified % of lost experience.
			getStat().addExp(Math.round(((_expBeforeDeath - getExp()) * restorePercent) / 100));
			setExpBeforeDeath(0);
		}
	}
	
	/**
	 * Calculates and applies the experience penalty for a character death.<br>
	 * This method determines the percentage of experience lost based on the level and the type of killer.<br>
	 * It also accounts for karma status, active events, and specific stats like raid or monster reductions.<br>
	 * Finally, it caps the loss and applies any reductions if the player is currently at war.
	 * @param killer The {@code Creature} that caused the death, used to determine specific reduction stats.
	 * @param atWar A boolean indicating if the character is currently in a war state.
	 */
	public void calculateDeathExpPenalty(Creature killer, boolean atWar)
	{
		final int level = getLevel();
		double percentLost = ExperienceLossData.getInstance().getPercentLost(level);
		
		// Calculate reduce exp lost stats.
		if (killer != null)
		{
			if (killer.isRaid())
			{
				percentLost *= calcStat(Stat.REDUCE_EXP_LOST_BY_RAID, 1);
			}
			else if (killer.isMonster())
			{
				percentLost *= calcStat(Stat.REDUCE_EXP_LOST_BY_MOB, 1);
			}
			else if (killer.isPlayable())
			{
				percentLost *= calcStat(Stat.REDUCE_EXP_LOST_BY_PVP, 1);
			}
		}
		
		// Calculate karma loss configuration.
		final int karma = getKarma();
		if (karma > 0)
		{
			percentLost *= RatesConfig.RATE_KARMA_EXP_LOST;
		}
		
		// Get the total exp for the current player level.
		long currentLevelExp = 0;
		if (!isOnEvent())
		{
			final int maxLevel = ExperienceData.getInstance().getMaxLevel();
			if (level < maxLevel)
			{
				final PlayerStat stats = getStat();
				currentLevelExp = stats.getExpForLevel(level + 1) - stats.getExpForLevel(level);
			}
			else
			{
				final PlayerStat stats = getStat();
				currentLevelExp = stats.getExpForLevel(maxLevel) - stats.getExpForLevel(maxLevel - 1);
			}
		}
		
		// Calculate the experience loss.
		long lostExp = 0;
		if (currentLevelExp > 0)
		{
			lostExp = Math.round((currentLevelExp * percentLost) / 100);
			
			// Capping loss to 10% of current level experience.
			lostExp = Math.min(lostExp, currentLevelExp / 10);
			
			// Reduce experience lost for festival kills, war kills and deaths inside a siege zone.
			if (isFestivalParticipant() || atWar)
			{
				lostExp /= 4;
			}
			
			// No exp loss for Advent Blessing.
			if (_nevitSystem.isAdventBlessingActive())
			{
				lostExp = 0;
			}
		}
		
		setExpBeforeDeath(getExp());
		getStat().removeExp(lostExp);
	}
	
	/**
	 * Checks if the current player is waiting in a party match.<br>
	 * This method queries the {@code PartyMatchWaitingList} instance.
	 * @return {@code true} if the player is in the waiting list, {@code false} otherwise.
	 */
	public boolean isPartyWaiting()
	{
		return PartyMatchWaitingList.getInstance().getPlayers().contains(this);
	}
	
	/**
	 * Sets the party room identifier for this player.<br>
	 * The value is stored in the {@code _partyroom} field.
	 * @param id The unique identifier of the party room.
	 */
	public void setPartyRoom(int id)
	{
		_partyroom = id;
	}
	
	/**
	 * Retrieves the current party room ID.
	 * @return The {@code int} value of the party room.
	 */
	public int getPartyRoom()
	{
		return _partyroom;
	}
	
	/**
	 * Checks if the player is currently in a party match room.<br>
	 * Returns {@code true} if the player is in a room.<br>
	 * Returns {@code false} otherwise.
	 * @return {@code true} if the player is in a party match room, {@code false} otherwise.
	 */
	public boolean isInPartyMatchRoom()
	{
		return _partyroom > 0;
	}
	
	/**
	 * Stops all active background tasks and timers for this actor.<br>
	 * This method cleans up various periodic updates such as HP regeneration, pet data, and task cycles.
	 */
	public void stopAllTimers()
	{
		stopHpMpRegeneration();
		stopWarnUserTakeBreak();
		stopWaterTask();
		stopFeed();
		storePetFood(_mountNpcId);
		stopRentPet();
		stopPvpRegTask();
		stopSoulTask();
		stopChargeTask();
		stopFameTask();
		stopVitalityTask();
		stopNevitHourglassTask();
		_recommendations.stopGiveTask();
	}
	
	/**
	 * Checks if the player currently has an active summon.
	 * @return {@code true} if a summon exists, {@code false} otherwise.
	 */
	@Override
	public boolean hasSummon()
	{
		return _summon != null;
	}
	
	/**
	 * Checks if the player currently has a pet.<br>
	 * This method verifies that the {@code _summon} object is not {@code null}.<br>
	 * It also checks if the summon is specifically a pet.
	 * @return {@code true} if the player has a pet, {@code false} otherwise.
	 */
	@Override
	public boolean hasPet()
	{
		return (_summon != null) && _summon.isPet();
	}
	
	/**
	 * Checks if the current actor has a servitor.<br>
	 * This method verifies that the {@code _summon} object is not {@code null}.<br>
	 * It also checks if the summon is a servitor type.
	 * @return {@code true} if the actor has a servitor, {@code false} otherwise.
	 */
	public boolean hasServitor()
	{
		return (_summon != null) && _summon.isServitor();
	}
	
	/**
	 * Retrieves the current {@code Summon} associated with this actor.
	 * @return the {@code Summon} object or {@code null} if none exists.
	 */
	public Summon getSummon()
	{
		return _summon;
	}
	
	/**
	 * Moves this player into the given {@code Instance} and keeps the active summon in the same instance.
	 * @param newInstance The {@code Instance} to enter, or {@code null} for none.
	 */
	@Override
	public synchronized void setInstance(Instance newInstance)
	{
		super.setInstance(newInstance);
		
		final Summon summon = _summon;
		if (summon != null)
		{
			summon.setInstance(newInstance);
		}
	}
	
	/**
	 * Retrieves the pet associated with this player.<br>
	 * The single summon slot is returned when it holds a pet.
	 * @return the {@code Summon} object representing the pet, or {@code null} if no pet exists.
	 */
	@Override
	public Summon getPet()
	{
		return (_summon != null) && _summon.isPet() ? _summon : null;
	}
	
	/**
	 * Retrieves the map of all active servitors.<br>
	 * The single summon slot is exposed as a one entry map when it holds a servitor.
	 * @return a {@code Map<Integer, Summon>} containing the servitors.
	 */
	@Override
	public Map<Integer, Summon> getServitors()
	{
		return (_summon != null) && _summon.isServitor() ? Collections.singletonMap(Integer.valueOf(_summon.getObjectId()), _summon) : Collections.emptyMap();
	}
	
	/**
	 * Retrieves any available servitor for the player.
	 * @return A random active {@code Summon}, or {@code null} when none exists.
	 */
	public Summon getAnyServitor()
	{
		return getServitors().values().stream().findAny().orElse(null);
	}
	
	/**
	 * Retrieves a list of all active summons for the player.<br>
	 * This includes all servitors and the primary pet.
	 * @return A {@code List} containing all {@code Summon} objects.
	 */
	public List<Summon> getServitorsAndPets()
	{
		final List<Summon> summons = new ArrayList<>();
		summons.addAll(getServitors().values());
		
		final Summon pet = getPet();
		if (pet != null)
		{
			summons.add(pet);
		}
		
		return summons;
	}
	
	/**
	 * Removes a specific servitor from the list of active servitors.<br>
	 * This method uses the unique identifier to locate and delete the entry.
	 * @param objectId The unique ID of the servitor to be removed.
	 */
	@Override
	public void removeServitor(int objectId)
	{
		if ((_summon != null) && _summon.isServitor() && (_summon.getObjectId() == objectId))
		{
			_summon = null;
		}
	}
	
	/**
	 * Retrieves the current decoy object.
	 * @return the {@code Decoy} instance.
	 */
	public Decoy getDecoy()
	{
		return _decoy;
	}
	
	/**
	 * Retrieves the current {@code Trap} associated with this entity.<br>
	 * This method returns the internal trap object stored in the field.<br>
	 * It may return {@code null} if no trap is currently set.
	 * @return The {@code Trap} object, or {@code null}.
	 */
	public Trap getTrap()
	{
		return _trap;
	}
	
	/**
	 * Sets the current pet for this actor.<br>
	 * This method updates the {@code _summon} field with the provided {@code Summon} object.
	 * @param summon The {@code Summon} to be set as the pet.
	 */
	public void setPet(Summon summon)
	{
		_summon = summon;
	}
	
	/**
	 * Sets the current {@code Decoy} for this actor.<br>
	 * This method updates the internal {@code _decoy} field.
	 * @param decoy The {@code Decoy} object to set.
	 */
	public void setDecoy(Decoy decoy)
	{
		_decoy = decoy;
	}
	
	/**
	 * Sets the current {@code Trap} for this actor.<br>
	 * This method updates the internal {@code _trap} field.
	 * @param trap The {@code Trap} object to set.
	 */
	public void setTrap(Trap trap)
	{
		_trap = trap;
	}
	
	/**
	 * Retrieves the collection of beasts tamed by the player.
	 * @return a {@code Collection} of {@code TamedBeast} objects.
	 */
	public Collection<TamedBeast> getTrainedBeasts()
	{
		return _tamedBeast;
	}
	
	/**
	 * Adds a new {@code TamedBeast} to the internal collection.<br>
	 * This method registers the beast so it can be managed by the owner.
	 * @param tamedBeast The {@code TamedBeast} object to add.
	 */
	public void addTrainedBeast(TamedBeast tamedBeast)
	{
		if (_tamedBeast == null)
		{
			_tamedBeast = ConcurrentHashMap.newKeySet();
		}
		
		_tamedBeast.add(tamedBeast);
	}
	
	/**
	 * Retrieves the current {@code RequestPartner} object.
	 * @return the {@code RequestPartner} associated with this entity.
	 */
	public RequestPartner getRequest()
	{
		return _request;
	}
	
	/**
	 * Sets the current active requester for this actor.<br>
	 * This method updates the {@code _activeRequester} field.
	 * @param requester The {@code Player} who is making the request.
	 */
	public void setActiveRequester(Player requester)
	{
		_activeRequester = requester;
	}
	
	/**
	 * Retrieves the current active requester.<br>
	 * This method checks if the request has expired and clears it if necessary.
	 * @return the {@code Player} who made the active request, or {@code null} if none exists.
	 */
	public Player getActiveRequester()
	{
		final Player requester = _activeRequester;
		if ((requester != null) && requester.isRequestExpired() && (_activeTradeList == null))
		{
			_activeRequester = null;
		}
		
		return _activeRequester;
	}
	
	/**
	 * Checks if the actor is currently processing a request.<br>
	 * It returns {@code true} if there is an active requester or if the request has not expired yet.
	 * @return {@code true} if a request is being processed, {@code false} otherwise.
	 */
	public boolean isProcessingRequest()
	{
		return (getActiveRequester() != null) || (_requestExpireTime > GameTimeTaskManager.getInstance().getGameTicks());
	}
	
	/**
	 * Checks if the player is currently involved in a transaction.<br>
	 * This includes active requests, trade lists, or pending request times.
	 * @return {@code true} if any transaction activity is detected, {@code false} otherwise.
	 */
	public boolean isProcessingTransaction()
	{
		return (getActiveRequester() != null) || (_activeTradeList != null) || (_requestExpireTime > GameTimeTaskManager.getInstance().getGameTicks());
	}
	
	/**
	 * Handles a transaction request from another player.<br>
	 * This method sets the expiration time for the current request.<br>
	 * It also registers this actor as the active requester for the {@code partner}.
	 * @param partner The {@code Player} who initiated the transaction.
	 */
	public void onTransactionRequest(Player partner)
	{
		_requestExpireTime = GameTimeTaskManager.getInstance().getGameTicks() + (REQUEST_TIMEOUT * GameTimeTaskManager.TICKS_PER_SECOND);
		partner.setActiveRequester(this);
	}
	
	/**
	 * Checks if the current request has expired.<br>
	 * It compares the expiration time against the current game ticks.
	 * @return {@code true} if the request is expired, {@code false} otherwise.
	 */
	public boolean isRequestExpired()
	{
		return _requestExpireTime <= GameTimeTaskManager.getInstance().getGameTicks();
	}
	
	/**
	 * Resets the request expiration time to {@code 0}.<br>
	 * This method is called when a transaction response is received.
	 */
	public void onTransactionResponse()
	{
		_requestExpireTime = 0;
	}
	
	/**
	 * Sets the current active warehouse for the player.<br>
	 * This updates the {@code _activeWarehouse} field with the provided {@code ItemContainer}.
	 * @param warehouse The {@code ItemContainer} to set as active.
	 */
	public void setActiveWarehouse(ItemContainer warehouse)
	{
		_activeWarehouse = warehouse;
	}
	
	/**
	 * Retrieves the currently active warehouse for the player.
	 * @return the {@code ItemContainer} of the active warehouse.
	 */
	public ItemContainer getActiveWarehouse()
	{
		return _activeWarehouse;
	}
	
	/**
	 * Sets the current active list of trades.<br>
	 * This updates the {@code _activeTradeList} field with the provided {@code TradeList}.
	 * @param tradeList The new {@code TradeList} to set as active.
	 */
	public void setActiveTradeList(TradeList tradeList)
	{
		_activeTradeList = tradeList;
	}
	
	/**
	 * Retrieves the list of currently active trades.
	 * @return a {@code TradeList} containing all active trade entries.
	 */
	public TradeList getActiveTradeList()
	{
		return _activeTradeList;
	}
	
	/**
	 * This method is called when a trade starts.<br>
	 * It initializes the {@code TradeList} for the current session.<br>
	 * It sends a system message and a packet to notify the player.
	 * @param partner The {@code Player} that the character is starting a trade with.
	 */
	public void onTradeStart(Player partner)
	{
		_activeTradeList = new TradeList(this);
		_activeTradeList.setPartner(partner);
		
		final SystemMessage msg = new SystemMessage(SystemMessageId.YOU_BEGIN_TRADING_WITH_C1);
		msg.addPcName(partner);
		sendPacket(msg);
		sendPacket(new TradeStart(this));
	}
	
	/**
	 * This method is called when a trade has been confirmed.<br>
	 * It sends a confirmation message to the player.<br>
	 * It also notifies the client that the trade with the other party is finished.
	 * @param partner The {@code Player} who was involved in the trade.
	 */
	public void onTradeConfirm(Player partner)
	{
		final SystemMessage msg = new SystemMessage(SystemMessageId.C1_HAS_CONFIRMED_THE_TRADE);
		msg.addPcName(partner);
		sendPacket(msg);
		sendPacket(TradeOtherDone.STATIC_PACKET);
	}
	
	/**
	 * Handles the logic when a trade is cancelled.<br>
	 * It clears the active trade list and notifies the partner.<br>
	 * A system message is sent to inform the player of the cancellation.
	 * @param partner The {@code Player} who was involved in the trade.
	 */
	public void onTradeCancel(Player partner)
	{
		if (_activeTradeList == null)
		{
			return;
		}
		
		_activeTradeList.lock();
		_activeTradeList = null;
		sendPacket(new TradeDone(0));
		final SystemMessage msg = new SystemMessage(SystemMessageId.C1_HAS_CANCELLED_THE_TRADE);
		msg.addPcName(partner);
		sendPacket(msg);
	}
	
	/**
	 * Handles the completion of a trade between players.<br>
	 * It clears the active trade list and sends a notification packet.<br>
	 * If {@code successfull} is {@code true}, it also sends a success message.
	 * @param successfull Indicates whether the trade was completed successfully.
	 */
	public void onTradeFinish(boolean successfull)
	{
		_activeTradeList = null;
		sendPacket(new TradeDone(1));
		if (successfull)
		{
			sendPacket(SystemMessageId.YOUR_TRADE_WAS_SUCCESSFUL);
		}
	}
	
	/**
	 * Initiates a trade session with another player.<br>
	 * This method notifies both participants that the trade has begun.
	 * @param partner The {@code Player} to start trading with.
	 */
	public void startTrade(Player partner)
	{
		onTradeStart(partner);
		partner.onTradeStart(this);
	}
	
	/**
	 * Cancels the current active trade for this player.<br>
	 * It notifies the trading partner to cancel their trade as well.<br>
	 * This method ensures that both parties are informed of the cancellation.
	 */
	public void cancelActiveTrade()
	{
		if (_activeTradeList == null)
		{
			return;
		}
		
		final Player partner = _activeTradeList.getPartner();
		if (partner != null)
		{
			partner.onTradeCancel(this);
		}
		
		onTradeCancel(this);
	}
	
	/**
	 * Retrieves the name of the store.
	 * @return The {@code String} name of the store.
	 */
	public String getStoreName()
	{
		return _storeName;
	}
	
	/**
	 * Sets the store name for the player.<br>
	 * If the provided {@code name} is {@code null}, it defaults to an empty string.
	 * @param name The name of the store to set.
	 */
	public void setStoreName(String name)
	{
		_storeName = name == null ? "" : name;
	}
	
	/**
	 * Retrieves the list of items currently being sold.<br>
	 * If the list does not exist, it creates a new {@code TradeList}.
	 * @return a {@code TradeList} containing the sell items.
	 */
	public TradeList getSellList()
	{
		if (_sellList == null)
		{
			_sellList = new TradeList(this);
		}
		
		return _sellList;
	}
	
	/**
	 * Retrieves the list of items currently being bought.<br>
	 * If the list does not exist, it creates a new {@code TradeList}.
	 * @return a {@code TradeList} containing the buy items.
	 */
	public TradeList getBuyList()
	{
		if (_buyList == null)
		{
			_buyList = new TradeList(this);
		}
		
		return _buyList;
	}
	
	/**
	 * Sets the type of private store for this player.<br>
	 * This method also handles removing the trader if the store is set to {@code NONE}.
	 * @param privateStoreType The new {@code PrivateStoreType} to assign.
	 */
	public void setPrivateStoreType(PrivateStoreType privateStoreType)
	{
		_privateStoreType = privateStoreType;
		if (OfflineTradeConfig.OFFLINE_DISCONNECT_FINISHED && (privateStoreType == PrivateStoreType.NONE) && _offlineMode.isEnabled())
		{
			OfflineTraderTable.getInstance().removeTrader(getObjectId());
			Disconnection.of(this).storeAndDelete();
		}
	}
	
	/**
	 * Retrieves the current type of the private store.
	 * @return the {@code PrivateStoreType} associated with this entity.
	 */
	public PrivateStoreType getPrivateStoreType()
	{
		return _privateStoreType;
	}
	
	/**
	 * Sets the {@code Clan} associated with this character.<br>
	 * If the provided {@code Clan} is {@code null}, all clan-related data is reset.<br>
	 * This method also verifies that the character is a member of the specified {@code Clan}.
	 * @param clan The {@code Clan} to assign to this character.
	 */
	public void setClan(Clan clan)
	{
		_clan = clan;
		if (clan == null)
		{
			setTitle("");
			_clanId = 0;
			_clanPrivileges = new ClanPrivileges();
			_pledgeType = 0;
			_powerGrade = 0;
			_lvlJoinedAcademy = 0;
			_apprentice = 0;
			_sponsor = 0;
			_activeWarehouse = null;
			return;
		}
		
		if (!clan.isMember(getObjectId()))
		{
			// Char has been kicked from clan.
			setClan(null);
			return;
		}
		
		_clanId = clan.getId();
	}
	
	/**
	 * Retrieves the {@code Clan} associated with this actor.
	 * @return the current {@code Clan} object.
	 */
	@Override
	public Clan getClan()
	{
		return _clan;
	}
	
	/**
	 * Checks if the current player is the leader of their clan.<br>
	 * It returns {@code false} if the player is not in a clan.<br>
	 * Otherwise, it compares the player's ID to the clan leader ID.
	 * @return {@code true} if the player is the clan leader, {@code false} otherwise.
	 */
	public boolean isClanLeader()
	{
		return (_clan != null) && (getObjectId() == _clan.getLeaderId());
	}
	
	/**
	 * Reduces the count of arrows or bolts in the left hand slot.<br>
	 * This method handles both quantity reduction and item destruction.<br>
	 * It updates the inventory weight and synchronizes with the client.
	 * @param bolts Set to {@code true} if the item is a bolt, otherwise {@code false}.
	 */
	@Override
	protected void reduceArrowCount(boolean bolts)
	{
		final Item arrows = _inventory.getPaperdollItem(Inventory.PAPERDOLL_LHAND);
		if (arrows == null)
		{
			_inventory.unEquipItemInSlot(Inventory.PAPERDOLL_LHAND);
			if (bolts)
			{
				_boltItem = null;
			}
			else
			{
				_arrowItem = null;
			}
			
			sendItemList(false);
			return;
		}
		
		// Adjust item quantity
		if (arrows.getCount() > 1)
		{
			synchronized (arrows)
			{
				arrows.changeCount(null, -1, this, null);
				arrows.setLastChange(Item.MODIFIED);
				_inventory.refreshWeight();
			}
		}
		else
		{
			// Destroy entire item and save to database.
			_inventory.destroyItem(ItemProcessType.NONE, arrows, this, null);
			_inventory.unEquipItemInSlot(Inventory.PAPERDOLL_LHAND);
			if (bolts)
			{
				_boltItem = null;
			}
			else
			{
				_arrowItem = null;
			}
			
			sendItemList(false);
			return;
		}
		
		final InventoryUpdate iu = new InventoryUpdate();
		iu.addModifiedItem(arrows);
		sendInventoryUpdate(iu);
	}
	
	/**
	 * Checks if the player has arrows equipped in their left hand.<br>
	 * If no arrows are equipped, it attempts to find and equip the correct ones for the current bow.<br>
	 * Updates the client with the new equipment status if an item is equipped.
	 * @return {@code true} if an arrow item is currently equipped, {@code false} otherwise.
	 */
	@Override
	protected boolean checkAndEquipArrows()
	{
		// Check if nothing is equipped in left hand.
		if (_inventory.getPaperdollItem(Inventory.PAPERDOLL_LHAND) == null)
		{
			// Get the Item of the arrows needed for this bow.
			_arrowItem = _inventory.findArrowForBow(getActiveWeaponItem());
			if (_arrowItem != null)
			{
				// Equip arrows needed in left hand.
				_inventory.setPaperdollItem(Inventory.PAPERDOLL_LHAND, _arrowItem);
				
				// Send a Server->Client packet ItemList to this Player to update left hand equipement.
				sendItemList(false);
			}
		}
		else
		{
			// Get the Item of arrows equipped in left hand.
			_arrowItem = _inventory.getPaperdollItem(Inventory.PAPERDOLL_LHAND);
		}
		
		return _arrowItem != null;
	}
	
	/**
	 * Checks if the player has bolts equipped or available to equip.<br>
	 * If the left hand is empty, it attempts to find and equip a suitable bolt item.<br>
	 * Updates the inventory state and sends a packet to the client if an item is equipped.
	 * @return {@code true} if a bolt item is currently equipped or found, {@code false} otherwise.
	 */
	@Override
	protected boolean checkAndEquipBolts()
	{
		// Check if nothing is equipped in left hand.
		if (_inventory.getPaperdollItem(Inventory.PAPERDOLL_LHAND) == null)
		{
			// Get the Item of the arrows needed for this bow.
			_boltItem = _inventory.findBoltForCrossBow(getActiveWeaponItem());
			if (_boltItem != null)
			{
				// Equip arrows needed in left hand.
				_inventory.setPaperdollItem(Inventory.PAPERDOLL_LHAND, _boltItem);
				
				// Send a Server->Client packet ItemList to this Player to update left hand equipement.
				sendItemList(false);
			}
		}
		else
		{
			// Get the Item of arrows equipped in left hand.
			_boltItem = _inventory.getPaperdollItem(Inventory.PAPERDOLL_LHAND);
		}
		
		return _boltItem != null;
	}
	
	/**
	 * Removes the weapon from the right hand slot.<br>
	 * Returns {@code true} if the weapon was successfully disarmed or if no weapon was equipped.<br>
	 * Returns {@code false} if the weapon cannot be removed due to restrictions like curses, combat flags, or force equip status.
	 * @return {@code true} if successful; {@code false} otherwise.
	 */
	public boolean disarmWeapons()
	{
		// If there is no weapon to disarm then return true.
		final Item wpn = _inventory.getPaperdollItem(Inventory.PAPERDOLL_RHAND);
		if (wpn == null)
		{
			return true;
		}
		
		// Don't allow disarming a cursed weapon.
		if (isCursedWeaponEquipped())
		{
			return false;
		}
		
		// Don't allow disarming a Combat Flag or Territory Ward.
		if (_combatFlagEquippedId)
		{
			return false;
		}
		
		// Don't allow disarming if the weapon is force equip.
		if (wpn.getWeaponItem().isForceEquip())
		{
			return false;
		}
		
		final Collection<Item> unequipped = _inventory.unEquipItemInBodySlotAndRecord(wpn.getTemplate().getBodyPart());
		final InventoryUpdate iu = new InventoryUpdate();
		for (Item itm : unequipped)
		{
			iu.addModifiedItem(itm);
		}
		
		sendInventoryUpdate(iu);
		
		abortAttack();
		broadcastUserInfo();
		
		// This can be 0 if the user pressed the right mousebutton twice very fast.
		if (!unequipped.isEmpty())
		{
			final SystemMessage sm;
			final Item unequippedItem = unequipped.iterator().next();
			if (unequippedItem.isEnchanted())
			{
				sm = new SystemMessage(SystemMessageId.THE_EQUIPMENT_S1_S2_HAS_BEEN_REMOVED);
				sm.addInt(unequippedItem.getEnchantLevel());
			}
			else
			{
				sm = new SystemMessage(SystemMessageId.S1_HAS_BEEN_DISARMED);
			}
			
			sm.addItemName(unequippedItem);
			sendPacket(sm);
		}
		
		return true;
	}
	
	/**
	 * Removes the shield from the left hand slot.<br>
	 * This method handles unequipping the item and updating the inventory.<br>
	 * It also cancels any current attacks and broadcasts updated user information.
	 * @return {@code true} if the operation was successful.
	 */
	public boolean disarmShield()
	{
		final Item sld = _inventory.getPaperdollItem(Inventory.PAPERDOLL_LHAND);
		if (sld != null)
		{
			final Collection<Item> unequipped = _inventory.unEquipItemInBodySlotAndRecord(sld.getTemplate().getBodyPart());
			final InventoryUpdate iu = new InventoryUpdate();
			for (Item itm : unequipped)
			{
				iu.addModifiedItem(itm);
			}
			
			sendInventoryUpdate(iu);
			
			abortAttack();
			broadcastUserInfo();
			
			// This can be 0 if the user pressed the right mousebutton twice very fast.
			if (!unequipped.isEmpty())
			{
				SystemMessage sm = null;
				final Item unequippedItem = unequipped.iterator().next();
				if (unequippedItem.isEnchanted())
				{
					sm = new SystemMessage(SystemMessageId.THE_EQUIPMENT_S1_S2_HAS_BEEN_REMOVED);
					sm.addInt(unequippedItem.getEnchantLevel());
				}
				else
				{
					sm = new SystemMessage(SystemMessageId.S1_HAS_BEEN_DISARMED);
				}
				
				sm.addItemName(unequippedItem);
				sendPacket(sm);
			}
		}
		
		return true;
	}
	
	/**
	 * Attempts to mount the provided {@code Summon} pet.<br>
	 * Checks for siege restrictions and player status before mounting.<br>
	 * Updates the actor's state and broadcasts the ride packet.
	 * @param pet The {@code Summon} object to be mounted.
	 * @return {@code true} if the mount was successful, {@code false} otherwise.
	 */
	public boolean mount(Summon pet)
	{
		// If mounts (excluding wyvern) are disallowed during siege, check if player is in a siege zone.
		if (!FeatureConfig.ALLOW_MOUNTS_DURING_SIEGE && isInsideZone(ZoneId.SIEGE))
		{
			final MountType type = MountType.findByNpcId(pet.getId());
			
			// Only allow mounting if the pet is a Strider and the player is the castle lord of the current siege castle.
			final Castle castle = CastleManager.getInstance().getCastle(this);
			final boolean isAllowed = (type == MountType.STRIDER) && (castle != null) && isClanLeader() && (getClanId() == castle.getOwnerId());
			
			if (!isAllowed)
			{
				sendMessage("You cannot mount during a siege.");
				return false;
			}
		}
		
		if (!disarmWeapons() || !disarmShield() || isTransformed())
		{
			return false;
		}
		
		getEffectList().stopAllToggles();
		setMount(pet.getId(), pet.getLevel());
		setMountObjectID(pet.getControlObjectId());
		startFeed(pet.getId());
		broadcastPacket(new Ride(this));
		
		// Notify self and others about speed change.
		broadcastUserInfo();
		
		pet.unSummon(this);
		return true;
	}
	
	/**
	 * Mounts a specific NPC as a ride for the player.<br>
	 * This method checks if the player is ready to mount before proceeding.<br>
	 * It updates the player's status and broadcasts the change to others.
	 * @param npcId The unique identifier of the NPC to be used as a mount.
	 * @param controlItemObjId The object ID for the item that controls the mount.
	 * @param useFood Whether to start feeding the mount automatically.
	 * @return {@code true} if the mounting process was successful, {@code false} otherwise.
	 */
	public boolean mount(int npcId, int controlItemObjId, boolean useFood)
	{
		if (!disarmWeapons() || !disarmShield() || isTransformed())
		{
			return false;
		}
		
		getEffectList().stopAllToggles();
		setMount(npcId, getLevel());
		setMountObjectID(controlItemObjId);
		broadcastPacket(new Ride(this));
		
		// Notify self and others about speed change.
		broadcastUserInfo();
		if (useFood)
		{
			startFeed(npcId);
		}
		
		return true;
	}
	
	/**
	 * Attempts to mount the player on a provided {@code Summon} pet.<br>
	 * This method checks if the player and the pet meet all requirements for mounting.<br>
	 * If the player is already mounted, it will attempt to dismount them instead.
	 * @param pet The {@code Summon} object that the player wants to ride.
	 * @return {@code true} if the mount or dismount action was successful, otherwise {@code false}.
	 */
	public boolean mountPlayer(Summon pet)
	{
		if ((pet != null) && pet.isMountable() && !isMounted() && !isBetrayed())
		{
			if (isDead())
			{
				// A strider cannot be ridden when dead.
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.A_STRIDER_CANNOT_BE_RIDDEN_WHEN_DEAD);
				return false;
			}
			else if (pet.isDead())
			{
				// A dead strider cannot be ridden.
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.A_DEAD_STRIDER_CANNOT_BE_RIDDEN);
				return false;
			}
			else if (pet.isInCombat() || pet.isRooted())
			{
				// A strider in battle cannot be ridden.
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.A_STRIDER_IN_BATTLE_CANNOT_BE_RIDDEN);
				return false;
			}
			else if (isInCombat())
			{
				// A strider cannot be ridden while in battle.
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.A_STRIDER_CANNOT_BE_RIDDEN_WHILE_IN_BATTLE);
				return false;
			}
			else if (_waitTypeSitting)
			{
				// A strider can be ridden only when standing.
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.A_STRIDER_CAN_BE_RIDDEN_ONLY_WHEN_STANDING);
				return false;
			}
			else if (_fishing)
			{
				// You can't mount, dismount, break and drop items while fishing.
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.YOU_CANNOT_DO_THAT_WHILE_FISHING_2);
				return false;
			}
			else if (isTransformed() || isCursedWeaponEquipped())
			{
				// No message needed, player while transformed doesn't have mount action.
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			else if (_inventory.getItemByItemId(9819) != null)
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				
				// FIXME: Wrong Message
				sendMessage("You cannot mount a steed while holding a flag.");
				return false;
			}
			else if (pet.isHungry())
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.A_HUNGRY_STRIDER_CANNOT_BE_MOUNTED_OR_DISMOUNTED);
				return false;
			}
			else if (!LocationUtil.checkIfInRange(200, this, pet, true))
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.YOU_ARE_TOO_FAR_AWAY_FROM_YOUR_MOUNT_TO_RIDE);
				return false;
			}
			else if (!pet.isDead() && !isMounted())
			{
				mount(pet);
			}
		}
		else if (isRentedPet())
		{
			stopRentPet();
		}
		else if (isMounted())
		{
			if ((_mountType == MountType.WYVERN) && isInsideZone(ZoneId.NO_LANDING) && !isGM())
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.YOU_ARE_NOT_ALLOWED_TO_DISMOUNT_IN_THIS_LOCATION);
				return false;
			}
			else if (isHungry())
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				sendPacket(SystemMessageId.A_HUNGRY_STRIDER_CANNOT_BE_MOUNTED_OR_DISMOUNTED);
				return false;
			}
			else
			{
				dismount();
			}
		}
		
		return true;
	}
	
	/**
	 * Attempts to dismount the player from their current mount.<br>
	 * Checks if the location is valid for dismounting.<br>
	 * Sends a failure packet and returns {@code false} if conditions are not met.<br>
	 * Updates the player state and broadcasts the change on success.
	 * @return {@code true} if the player successfully dismounted, or {@code false} otherwise.
	 */
	public boolean dismount()
	{
		if (ZoneManager.getInstance().getZone(getX(), getY(), getZ() - 300, WaterZone.class) == null)
		{
			final int z = getZ();
			if (!isGM() && !isInWater() && (z > 10000))
			{
				sendPacket(SystemMessageId.YOU_ARE_NOT_ALLOWED_TO_DISMOUNT_IN_THIS_LOCATION);
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			// Skip elevation check only in NoLandingZone.
			if (!isInsideZone(ZoneId.NO_LANDING) && ((GeoEngine.getInstance().getHeight(getX(), getY(), z) + 300) < z))
			{
				sendPacket(SystemMessageId.YOU_CANNOT_DISMOUNT_FROM_THIS_ELEVATION);
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
		}
		else
		{
			ThreadPool.schedule(() ->
			{
				if (isInWater())
				{
					broadcastUserInfo();
				}
			}, 1500);
		}
		
		final boolean wasFlying = isFlying();
		sendPacket(new SetupGauge(getObjectId(), 3, 0, 0));
		final int petId = _mountNpcId;
		setMount(0, 0);
		stopFeed();
		if (wasFlying)
		{
			removeSkill(CommonSkill.WYVERN_BREATH.getSkill());
		}
		
		broadcastPacket(new Ride(this));
		setMountObjectID(0);
		storePetFood(petId);
		
		// Notify self and others about speed change.
		broadcastUserInfo();
		
		return true;
	}
	
	/**
	 * Sets the current uptime for the actor.<br>
	 * This updates the internal {@code _uptime} field with the provided value.
	 * @param time The new uptime value to set.
	 */
	public void setUptime(long time)
	{
		_uptime = time;
	}
	
	/**
	 * Calculates the total time the server has been running.<br>
	 * It returns the difference between the current system time and the start time.
	 * @return The uptime in milliseconds as a {@code long}.
	 */
	public long getUptime()
	{
		return System.currentTimeMillis() - _uptime;
	}
	
	/**
	 * Checks if the actor is currently invulnerable.<br>
	 * This method returns {@code true} if the actor is invulnerable or protected from teleportation.
	 * @return {@code true} if the actor cannot be damaged or moved, {@code false} otherwise.
	 */
	@Override
	public boolean isInvul()
	{
		return super.isInvul() || isTeleportProtected();
	}
	
	/**
	 * Checks if the actor is currently in a party.<br>
	 * Returns {@code true} if the actor belongs to a party.<br>
	 * Returns {@code false} if the actor is not in a party.
	 * @return {@code true} if in a party, {@code false} otherwise.
	 */
	@Override
	public boolean isInParty()
	{
		return _party != null;
	}
	
	/**
	 * Sets the current {@code Party} for this actor.<br>
	 * This method updates the internal {@code _party} field.
	 * @param party The {@code Party} object to assign.
	 */
	public void setParty(Party party)
	{
		_party = party;
	}
	
	/**
	 * Adds the current actor to a specific party.<br>
	 * This method updates the internal {@code _party} field.<br>
	 * It also adds this actor as a member to the provided {@code Party}.
	 * @param party The {@code Party} object to join.
	 */
	public void joinParty(Party party)
	{
		if (party != null)
		{
			// First set the party otherwise this wouldn't be considered.
			// as in a party into the Creature.updateEffectIcons() call.
			_party = party;
			party.addPartyMember(this);
		}
	}
	
	/**
	 * Removes the actor from their current party.<br>
	 * This method sets the internal {@code _party} reference to {@code null}.<br>
	 * It notifies the party that the member has disconnected.
	 */
	public void leaveParty()
	{
		if (isInParty())
		{
			_party.removePartyMember(this, PartyMessageType.DISCONNECTED);
			_party = null;
		}
	}
	
	/**
	 * Retrieves the {@code Party} associated with this actor.
	 * @return the current {@code Party} object.
	 */
	@Override
	public Party getParty()
	{
		return _party;
	}
	
	/**
	 * Retrieves the current command channel for this actor.<br>
	 * This method returns {@code null} if the actor is not currently in a command channel.
	 * @return the {@code CommandChannel} object or {@code null}.
	 */
	public CommandChannel getCommandChannel()
	{
		return isInParty() && _party.isInCommandChannel() ? _party.getCommandChannel() : null;
	}
	
	/**
	 * Checks if the actor is currently in a command channel.
	 * @return {@code true} if the player's party is part of a command channel, {@code false} otherwise.
	 */
	public boolean isInCommandChannel()
	{
		return isInParty() && _party.isInCommandChannel();
	}
	
	/**
	 * Retrieves the type of group the actor is currently in.<br>
	 * It checks if the player is in a party or a command channel.<br>
	 * Returns {@code GroupType.NONE} if the player is not in any group.
	 * @return The current {@code GroupType} of the actor.
	 */
	public GroupType getGroupType()
	{
		return isInParty() ? (_party.isInCommandChannel() ? GroupType.COMMAND_CHANNEL : GroupType.PARTY) : GroupType.NONE;
	}
	
	/**
	 * Sets the distribution type for the party.<br>
	 * This method updates the {@code _partyDistributionType} field.
	 * @param pdt The new {@code PartyDistributionType} to assign.
	 */
	public void setPartyDistributionType(PartyDistributionType pdt)
	{
		_partyDistributionType = pdt;
	}
	
	/**
	 * Retrieves the current party distribution type.<br>
	 * This value determines how parties are distributed in the game.
	 * @return the {@code PartyDistributionType} of the player.
	 */
	public PartyDistributionType getPartyDistributionType()
	{
		return _partyDistributionType;
	}
	
	/**
	 * Checks if the actor has Game Master privileges.<br>
	 * This method queries the current access level of the entity.
	 * @return {@code true} if the actor is a Game Master, {@code false} otherwise.
	 */
	@Override
	public boolean isGM()
	{
		return getAccessLevel().isGm();
	}
	
	/**
	 * Updates the player's access level based on the provided value.<br>
	 * This method updates the name and title colors of the {@code PlayerAppearance}.<br>
	 * It also registers the character in the {@code PlayerInfoTable}.
	 * @param level The integer value representing the desired access level.
	 */
	public void setAccessLevel(int level)
	{
		_accessLevel = AdminData.getInstance().getAccessLevel(level);
		_appearance.setNameColor(_accessLevel.getNameColor());
		_appearance.setTitleColor(_accessLevel.getTitleColor());
		broadcastUserInfo();
		
		PlayerInfoTable.getInstance().addName(this);
		
		if (!AdminData.getInstance().hasAccessLevel(level))
		{
			LOGGER.warning("Tried to set unregistered access level " + level + " for " + this + ". Setting access level without privileges!");
		}
		else if (level > 0)
		{
			LOGGER.warning(_accessLevel.getName() + " access level set for character " + getName() + "! Just a warning to be careful ;)");
		}
	}
	
	/**
	 * Updates the access level for the current account.<br>
	 * This method notifies the {@code LoginServerThread} of the new permission level.
	 * @param level The new integer value representing the access level.
	 */
	public void setAccountAccesslevel(int level)
	{
		LoginServerThread.getInstance().sendAccessLevel(getAccountName(), level);
	}
	
	/**
	 * Retrieves the current access level of the actor.<br>
	 * It checks for global admin rights before returning the specific level.
	 * @return the {@code AccessLevel} of this actor.
	 */
	@Override
	public AccessLevel getAccessLevel()
	{
		if (GeneralConfig.EVERYBODY_HAS_ADMIN_RIGHTS)
		{
			return AdminData.getInstance().getMasterAccessLevel();
		}
		
		if (_accessLevel == null)
		{
			setAccessLevel(0);
		}
		
		return _accessLevel;
	}
	
	/**
	 * Schedules a task to update the player status.<br>
	 * This method refreshes overloaded and expertise penalty values.<br>
	 * It then broadcasts updated information to all relevant players.
	 */
	public void updateAndBroadcastStatus()
	{
		if (_updateAndBroadcastStatusTask == null)
		{
			_updateAndBroadcastStatusTask = ThreadPool.schedule(() ->
			{
				refreshOverloaded();
				refreshExpertisePenalty();
				
				// Send a Server->Client packet UserInfo to this Player and CharInfo to all known players (broadcast).
				broadcastUserInfo();
				
				_updateAndBroadcastStatusTask = null;
			}, 50);
		}
	}
	
	/**
	 * Updates the user information for this player.<br>
	 * Sends a {@code RelationChanged} packet to all visible players.<br>
	 * This method also handles updates for any active summons.
	 */
	public void setKarmaFlag()
	{
		updateUserInfo();
		World.forEachVisibleObject(this, Player.class, player ->
		{
			if (!isVisibleFor(player))
			{
				return;
			}
			
			player.sendPacket(new RelationChanged(this, getRelation(player), isAutoAttackable(player)));
			if (hasSummon())
			{
				player.sendPacket(new RelationChanged(_summon, getRelation(player), isAutoAttackable(player)));
			}
		});
	}
	
	/**
	 * Updates all nearby players about the current karma status.<br>
	 * This method sends a {@code StatusUpdate} packet to the local player.<br>
	 * It also broadcasts {@code RelationChanged} packets to all visible {@code Player} objects.
	 */
	public void broadcastKarma()
	{
		final StatusUpdate su = new StatusUpdate(this);
		su.addAttribute(StatusUpdate.KARMA, getKarma());
		sendPacket(su);
		
		World.forEachVisibleObject(this, Player.class, player ->
		{
			if (!isVisibleFor(player))
			{
				return;
			}
			
			player.sendPacket(new RelationChanged(this, getRelation(player), isAutoAttackable(player)));
			if (hasSummon())
			{
				player.sendPacket(new RelationChanged(_summon, getRelation(player), isAutoAttackable(player)));
			}
		});
	}
	
	/**
	 * Updates the online status of the player.<br>
	 * This method also optionally updates the database if requested.
	 * @param isOnline The new online status to set.
	 * @param updateInDb Whether to save the change to the database.
	 */
	public void setOnlineStatus(boolean isOnline, boolean updateInDb)
	{
		if (_isOnline != isOnline)
		{
			_isOnline = isOnline;
		}
		
		// Update the characters table of the database with online status and lastAccess (called when login and logout).
		if (updateInDb)
		{
			updateOnlineStatus();
		}
	}
	
	/**
	 * Updates the status of whether the player is currently inside an In7s dungeon.<br>
	 * This flag determines specific behaviors for characters within that zone.
	 * @param isIn7sDungeon The boolean value to set for the dungeon status.
	 */
	public void setIn7sDungeon(boolean isIn7sDungeon)
	{
		_isIn7sDungeon = isIn7sDungeon;
	}
	
	/**
	 * Updates the online status of the character in the database.<br>
	 * It sets the {@code online} flag and updates the {@code lastAccess} timestamp.<br>
	 * The operation uses the current object ID to identify the correct record.
	 */
	public void updateOnlineStatus()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE characters SET online=?, lastAccess=? WHERE charId=?"))
		{
			ps.setInt(1, isOnlineInt());
			ps.setLong(2, System.currentTimeMillis());
			ps.setInt(3, getObjectId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed updating character online status.", e);
		}
	}
	
	/**
	 * Creates a new character entry in the database.<br>
	 * This method inserts all player statistics and appearance data into the table.<br>
	 * It returns {@code true} if the insertion is successful.<br>
	 * It returns {@code false} if an error occurs during the database operation.
	 * @return {@code true} if the character was created successfully, otherwise {@code false}.
	 */
	private boolean createDb()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(INSERT_CHARACTER))
		{
			ps.setString(1, _accountName);
			ps.setInt(2, getObjectId());
			ps.setString(3, getName());
			ps.setInt(4, getLevel());
			ps.setInt(5, getMaxHp());
			ps.setDouble(6, getCurrentHp());
			ps.setInt(7, getMaxCp());
			ps.setDouble(8, getCurrentCp());
			ps.setInt(9, getMaxMp());
			ps.setDouble(10, getCurrentMp());
			ps.setInt(11, _appearance.getFace());
			ps.setInt(12, _appearance.getHairStyle());
			ps.setInt(13, _appearance.getHairColor());
			ps.setInt(14, _appearance.isFemale() ? 1 : 0);
			ps.setLong(15, getExp());
			ps.setLong(16, getSp());
			ps.setInt(17, getKarma());
			ps.setInt(18, _fame);
			ps.setInt(19, _pvpKills);
			ps.setInt(20, _pkKills);
			ps.setInt(21, _clanId);
			ps.setInt(22, getRace().ordinal());
			ps.setInt(23, getPlayerClass().getId());
			ps.setLong(24, _deleteTimer);
			ps.setInt(25, hasDwarvenCraft() ? 1 : 0);
			ps.setString(26, getTitle());
			ps.setInt(27, _appearance.getTitleColor());
			ps.setInt(28, getAccessLevel().getLevel());
			ps.setInt(29, isOnlineInt());
			ps.setInt(30, _isIn7sDungeon ? 1 : 0);
			ps.setInt(31, _clanPrivileges.getMask());
			ps.setInt(32, _wantsPeace);
			ps.setInt(33, _baseClass);
			ps.setInt(34, _newbie);
			ps.setInt(35, _noble ? 1 : 0);
			ps.setLong(36, 0);
			ps.setTimestamp(37, new Timestamp(_createDate.getTimeInMillis()));
			ps.setLong(38, System.currentTimeMillis());
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not insert char data: " + e.getMessage(), e);
			return false;
		}
		
		return true;
	}
	
	/**
	 * This method reconstructs a {@code Player} object from the database.<br>
	 * It loads all character data including stats, inventory, and skills.<br>
	 * The process uses the provided unique identifier to fetch records.
	 * @param objectId The unique ID of the player to restore.
	 * @return The fully populated {@code Player} object or {@code null} if not found.
	 */
	private static Player restore(int objectId)
	{
		Player player = null;
		double currentCp = 0;
		double currentHp = 0;
		double currentMp = 0;
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(RESTORE_CHARACTER))
		{
			// Retrieve the Player from the characters table of the database.
			ps.setInt(1, objectId);
			try (ResultSet rset = ps.executeQuery())
			{
				if (rset.next())
				{
					final int activeClassId = rset.getInt("classid");
					final boolean female = rset.getInt("sex") != Sex.MALE.ordinal();
					final PlayerTemplate template = PlayerTemplateData.getInstance().getTemplate(activeClassId);
					final PlayerAppearance app = new PlayerAppearance(rset.getByte("face"), rset.getByte("hairColor"), rset.getByte("hairStyle"), female);
					player = new Player(objectId, template, rset.getString("account_name"), app);
					player.setName(rset.getString("char_name"));
					player.setLastAccess(rset.getLong("lastAccess"));
					
					final PlayerStat stat = player.getStat();
					stat.setExp(rset.getLong("exp"));
					player.setExpBeforeDeath(rset.getLong("expBeforeDeath"));
					stat.setLevel(rset.getByte("level"));
					stat.setSp(rset.getLong("sp"));
					
					player.setWantsPeace(rset.getInt("wantspeace"));
					
					player.setHeading(rset.getInt("heading"));
					
					player.setKarma(rset.getInt("karma"));
					player.setFame(rset.getInt("fame"));
					player.setPvpKills(rset.getInt("pvpkills"));
					player.setPkKills(rset.getInt("pkkills"));
					player.setOnlineTime(rset.getLong("onlinetime"));
					player.setNewbie(rset.getInt("newbie"));
					player.setNoble(rset.getInt("nobless") == 1);
					
					final int factionId = rset.getInt("faction");
					if (factionId == 1)
					{
						player.setGood();
					}
					
					if (factionId == 2)
					{
						player.setEvil();
					}
					
					player.setClanJoinExpiryTime(rset.getLong("clan_join_expiry_time"));
					if (player.getClanJoinExpiryTime() < System.currentTimeMillis())
					{
						player.setClanJoinExpiryTime(0);
					}
					
					player.setClanCreateExpiryTime(rset.getLong("clan_create_expiry_time"));
					if (player.getClanCreateExpiryTime() < System.currentTimeMillis())
					{
						player.setClanCreateExpiryTime(0);
					}
					
					player.setPcCafePoints(rset.getInt("pccafe_points"));
					player.setPowerGrade(rset.getInt("power_grade"));
					player.setPledgeType(rset.getInt("subpledge"));
					// player.setApprentice(rs.getInt("apprentice"));
					player.setDeleteTimer(rset.getLong("deletetime"));
					player.setTitle(rset.getString("title"));
					player.setAccessLevel(rset.getInt("accesslevel"));
					final int titleColor = rset.getInt("title_color");
					if (titleColor != PlayerAppearance.DEFAULT_TITLE_COLOR)
					{
						player.getAppearance().setTitleColor(titleColor);
					}
					
					player.setFistsWeaponItem(player.findFistsWeaponItem(activeClassId));
					player.setUptime(System.currentTimeMillis());
					
					currentHp = rset.getDouble("curHp");
					currentCp = rset.getDouble("curCp");
					currentMp = rset.getDouble("curMp");
					player._classIndex = 0;
					try
					{
						player.setBaseClass(rset.getInt("base_class"));
					}
					catch (Exception e)
					{
						// TODO: Should this be logged?
						player.setBaseClass(activeClassId);
					}
					
					// Restore Subclass Data (cannot be done earlier in function).
					if (restoreSubClassData(player) && (activeClassId != player.getBaseClass()))
					{
						for (SubClassHolder subClass : player.getSubClasses().values())
						{
							if (subClass.getId() == activeClassId)
							{
								player._classIndex = subClass.getClassIndex();
							}
						}
					}
					
					if ((player.getClassIndex() == 0) && (activeClassId != player.getBaseClass()))
					{
						// A subclass is in use but does not exist in the database, indicating a possible restart-while-modify subclass cheat attempt.
						// Switching to use base class.
						player.setPlayerClass(player.getBaseClass());
						LOGGER.warning(player + " reverted to base class. Possibly has tried a relogin exploit while subclassing.");
					}
					else
					{
						player._activeClass = activeClassId;
					}
					
					player.setApprentice(rset.getInt("apprentice"));
					player.setSponsor(rset.getInt("sponsor"));
					player.setLvlJoinedAcademy(rset.getInt("lvl_joined_academy"));
					player.setIn7sDungeon(rset.getInt("isin7sdungeon") == 1);
					CursedWeaponsManager.getInstance().checkPlayer(player);
					
					player.getDeathPenalty().setLevel(rset.getInt("death_penalty_level"));
					
					player.setVitalityPoints(rset.getInt("vitality_points"), true);
					
					// Set the x,y,z position of the Player and make it invisible.
					final int x = rset.getInt("x");
					final int y = rset.getInt("y");
					final int z = GeoEngine.getInstance().getHeight(x, y, rset.getInt("z"));
					player.setXYZInvisible(x, y, z);
					player.setLastServerPosition(x, y, z);
					
					// Set Teleport Bookmark Slot.
					player.setBookmarkSlot(rset.getInt("BookmarkSlot"));
					
					player.getCreateDate().setTimeInMillis(rset.getTimestamp("createDate").getTime());
					
					// Language
					player.setLang(rset.getString("language"));
					
					// Set Hero status if it applies
					player.setHero(Hero.getInstance().isHero(objectId));
					
					final int clanId = rset.getInt("clanid");
					Clan clan = null;
					if (clanId > 0)
					{
						clan = ClanTable.getInstance().getClan(clanId);
						player.setClan(clan);
						if ((clan != null) && clan.isMember(objectId))
						{
							if (clan.getLeaderId() != player.getObjectId())
							{
								if (player.getPowerGrade() == 0)
								{
									player.setPowerGrade(5);
								}
								
								player.setClanPrivileges(clan.getRankPrivs(player.getPowerGrade()));
							}
							else
							{
								player.getClanPrivileges().enableAll();
								player.setPowerGrade(1);
							}
							
							player.setPledgeClass(ClanMember.calculatePledgeClass(player));
						}
					}
					
					if (clan == null)
					{
						if (player.isNoble())
						{
							player.setPledgeClass(5);
						}
						
						if (player.isHero())
						{
							player.setPledgeClass(8);
						}
						
						player.getClanPrivileges().disableAll();
					}
					
					// Retrieve the name and ID of the other characters assigned to this account.
					try (PreparedStatement stmt = con.prepareStatement("SELECT charId, char_name FROM characters WHERE account_name=? AND charId<>? AND deletetime=0"))
					{
						stmt.setString(1, player._accountName);
						stmt.setInt(2, objectId);
						try (ResultSet chars = stmt.executeQuery())
						{
							while (chars.next())
							{
								player._chars.put(chars.getInt("charId"), chars.getString("char_name"));
							}
						}
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed loading character.", e);
		}
		
		if (player == null)
		{
			return null;
		}
		
		// Retrieve from the database all items of this Player and add them to _inventory.
		player.getInventory().restore();
		player.getWarehouse().restore();
		player.getFreight().restore();
		
		// Retrieve from the database all skills of this Player and add them to _skills.
		player.restoreSkills();
		
		// Retrieve from the database all macros of this Player and add them to _macros.
		player.getMacros().restoreMe();
		
		// Retrieve from the database all shortcuts of this Player and add them to _shortcuts.
		player.restoreShortcuts();
		
		// Retrieve from the database all henna of this Player and add them to _hennas.
		player.getHennaList().restore();
		
		// Retrieve from the database all teleport bookmark of this Player and add them to _teleportBookmarks.
		player.getTeleportBookmarkList().restore();
		
		// Retrieve from the database the recipe book of this Player.
		player.getRecipeBook().restore(true);
		
		// Restore Recipe Shop list.
		if (PlayerConfig.STORE_RECIPE_SHOPLIST)
		{
			player.getRecipeBook().restoreShop();
		}
		
		// Load Premium Item List.
		player.getPremiumItemList().restore();
		
		// Restore items in pet inventory.
		player.restorePetInventoryItems();
		
		// Reward auto-get skills and all available skills if auto-learn skills is true.
		player.rewardSkills();
		
		player.restoreItemReuse();
		
		// Restore current Cp, HP and MP values.
		player.setCurrentCp(currentCp);
		player.setCurrentHp(currentHp);
		player.setCurrentMp(currentMp);
		
		player.setOriginalCpHpMp(currentCp, currentHp, currentMp);
		if (currentHp < 0.5)
		{
			player.setDead(true);
			player.stopHpMpRegeneration();
		}
		
		// Restore pet if exists in the world.
		player.setPet(World.getPet(player.getObjectId()));
		if (player.hasSummon())
		{
			player.getSummon().setOwner(player);
		}
		
		// Update the overloaded status of the Player.
		player.refreshOverloaded();
		
		// Update the expertise status of the Player.
		player.refreshExpertisePenalty();
		
		player.getFriends().restore();
		
		player.setOnlineStatus(true, false);
		
		PlayerAutoSaveTaskManager.getInstance().add(player);
		
		return player;
	}
	
	/**
	 * Retrieves the mail forum associated with this actor.<br>
	 * It creates a new forum if one does not already exist.
	 * @return the {@code Forum} object for the mail system.
	 */
	public Forum getMail()
	{
		if (_forumMail == null)
		{
			final String name = getName();
			setMail(ForumsBBSManager.getInstance().getForumByName("MailRoot").getChildByName(name));
			
			if (_forumMail == null)
			{
				ForumsBBSManager.getInstance().createNewForum(name, ForumsBBSManager.getInstance().getForumByName("MailRoot"), Forum.MAIL, Forum.OWNERONLY, getObjectId());
				setMail(ForumsBBSManager.getInstance().getForumByName("MailRoot").getChildByName(name));
			}
		}
		
		return _forumMail;
	}
	
	/**
	 * Sets the current {@code Forum} for mail. <br>
	 * This method updates the internal {@code _forumMail} field.
	 * @param forum The {@code Forum} object to assign.
	 */
	public void setMail(Forum forum)
	{
		_forumMail = forum;
	}
	
	/**
	 * Retrieves the memo forum associated with this account.<br>
	 * If the memo does not exist, it will be created automatically.
	 * @return the {@code Forum} object for the user's memo.
	 */
	public Forum getMemo()
	{
		if (_forumMemo == null)
		{
			setMemo(ForumsBBSManager.getInstance().getForumByName("MemoRoot").getChildByName(_accountName));
			
			if (_forumMemo == null)
			{
				ForumsBBSManager.getInstance().createNewForum(_accountName, ForumsBBSManager.getInstance().getForumByName("MemoRoot"), Forum.MEMO, Forum.OWNERONLY, getObjectId());
				setMemo(ForumsBBSManager.getInstance().getForumByName("MemoRoot").getChildByName(_accountName));
			}
		}
		
		return _forumMemo;
	}
	
	/**
	 * Sets the memo for the current forum.<br>
	 * This method updates the {@code _forumMemo} field with the provided {@code Forum} object.
	 * @param forum The {@code Forum} object to set as the memo.
	 */
	public void setMemo(Forum forum)
	{
		_forumMemo = forum;
	}
	
	/**
	 * Restores the subclass data for a specific {@code Player} from the database.<br>
	 * It populates the player's subclass collection with information like level and experience.<br>
	 * If an error occurs during the database operation, it logs a warning message.
	 * @param player The {@code Player} object whose subclasses need to be restored.
	 * @return Always returns {@code true}.
	 */
	private static boolean restoreSubClassData(Player player)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(RESTORE_CHAR_SUBCLASSES))
		{
			ps.setInt(1, player.getObjectId());
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					final SubClassHolder subClass = new SubClassHolder();
					subClass.setPlayerClass(rs.getInt("class_id"));
					subClass.setLevel(rs.getByte("level"));
					subClass.setExp(rs.getLong("exp"));
					subClass.setSp(rs.getLong("sp"));
					subClass.setClassIndex(rs.getInt("class_index"));
					
					// Enforce the correct indexing of _subClasses against their class indexes.
					player.getSubClasses().put(subClass.getClassIndex(), subClass);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not restore classes for " + player.getName() + ": " + e.getMessage(), e);
		}
		
		return true;
	}
	
	/**
	 * Retrieves the {@code PremiumItemList} of this player.
	 * @return the {@code PremiumItemList} of this player.
	 */
	public PremiumItemList getPremiumItemList()
	{
		return _premiumItemList;
	}
	
	/**
	 * Saves the current character data to the database.<br>
	 * This method handles base stats, sub-stats, and items.<br>
	 * It also updates inventory, warehouse, and freight information.
	 * @param storeActiveEffects Determines whether active effects should be saved when {@code true}.
	 */
	public synchronized void store(boolean storeActiveEffects)
	{
		storeCharBase();
		storeCharSub();
		storeEffect(storeActiveEffects);
		storeItemReuseDelay();
		if (PlayerConfig.STORE_RECIPE_SHOPLIST)
		{
			_recipeBook.storeShop();
		}
		
		SevenSigns.getInstance().saveSevenSignsData(getObjectId());
		
		final PlayerVariables vars = getScript(PlayerVariables.class);
		if (vars != null)
		{
			vars.storeMe();
		}
		
		final AccountVariables aVars = getScript(AccountVariables.class);
		if (aVars != null)
		{
			aVars.storeMe();
		}
		
		getInventory().updateDatabase();
		getWarehouse().updateDatabase();
		getFreight().updateDatabase();
	}
	
	/**
	 * Saves the current state of the actor to the database.<br>
	 * This method calls {@code store(true)} to ensure all data is persisted.
	 */
	@Override
	public void storeMe()
	{
		store(true);
	}
	
	/**
	 * Saves the character's base statistics and appearance to the database.<br>
	 * This method updates various fields including experience, level, and health.<br>
	 * It also records location data and clan information.<br>
	 * Any errors during the database update are logged as a warning.
	 */
	private void storeCharBase()
	{
		// Get the exp, level, and sp of base class to store in base table.
		final long exp = getStat().getBaseExp();
		final int level = getStat().getBaseLevel();
		final long sp = getStat().getBaseSp();
		// A passenger of a ship is saved where it lets passengers off, the ship is gone at the next login.
		final Vehicle vehicle = _vehicle;
		final Location savedLocation = (vehicle != null) && (vehicle.isBoat() || vehicle.isAirShip()) ? vehicle.getOustLoc() : (_observerMode.isActive() ? _lastLoc : getLocation());
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(UPDATE_CHARACTER))
		{
			ps.setInt(1, level);
			ps.setInt(2, getMaxHp());
			ps.setDouble(3, getCurrentHp());
			ps.setInt(4, getMaxCp());
			ps.setDouble(5, getCurrentCp());
			ps.setInt(6, getMaxMp());
			ps.setDouble(7, getCurrentMp());
			ps.setInt(8, _appearance.getFace());
			ps.setInt(9, _appearance.getHairStyle());
			ps.setInt(10, _appearance.getHairColor());
			ps.setInt(11, _appearance.isFemale() ? 1 : 0);
			ps.setInt(12, getHeading());
			ps.setInt(13, savedLocation.getX());
			ps.setInt(14, savedLocation.getY());
			ps.setInt(15, savedLocation.getZ());
			ps.setLong(16, exp);
			ps.setLong(17, _expBeforeDeath);
			ps.setLong(18, sp);
			ps.setInt(19, getKarma());
			ps.setInt(20, _fame);
			ps.setInt(21, _pvpKills);
			ps.setInt(22, _pkKills);
			ps.setInt(23, _clanId);
			ps.setInt(24, getRace().ordinal());
			ps.setInt(25, getPlayerClass().getId());
			ps.setLong(26, _deleteTimer);
			ps.setString(27, getTitle());
			ps.setInt(28, _appearance.getTitleColor());
			ps.setInt(29, getAccessLevel().getLevel());
			ps.setInt(30, isOnlineInt());
			ps.setInt(31, _isIn7sDungeon ? 1 : 0);
			ps.setInt(32, _clanPrivileges.getMask());
			ps.setInt(33, _wantsPeace);
			ps.setInt(34, _baseClass);
			long totalOnlineTime = _onlineTime;
			if (_onlineBeginTime > 0)
			{
				totalOnlineTime += (System.currentTimeMillis() - _onlineBeginTime) / 1000;
			}
			
			ps.setLong(35, _offlineMode.getShopStartTime() > 0 ? _onlineTime : totalOnlineTime);
			ps.setInt(36, _newbie);
			ps.setInt(37, _noble ? 1 : 0);
			ps.setInt(38, _powerGrade);
			ps.setInt(39, _pledgeType);
			ps.setInt(40, _lvlJoinedAcademy);
			ps.setLong(41, _apprentice);
			ps.setLong(42, _sponsor);
			ps.setLong(43, _clanJoinExpiryTime);
			ps.setLong(44, _clanCreateExpiryTime);
			ps.setString(45, getName());
			ps.setLong(46, _deathPenalty.getLevel());
			ps.setInt(47, _bookmarkSlot);
			ps.setInt(48, getVitalityPoints());
			ps.setString(49, _lang);
			int factionId = 0;
			if (_isGood)
			{
				factionId = 1;
			}
			
			if (_isEvil)
			{
				factionId = 2;
			}
			
			ps.setInt(50, factionId);
			ps.setInt(51, _pcCafePoints);
			ps.setInt(52, getObjectId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not store char base data: " + this + " - " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves the current sub-class data to the database.<br>
	 * This method updates experience, skill points, level, and other stats.<br>
	 * It uses a batch update to process all active sub-classes for the character.
	 */
	private void storeCharSub()
	{
		if (getTotalSubClasses() <= 0)
		{
			return;
		}
		
		// TODO(Zoey76): Refactor this to use batch.
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(UPDATE_CHAR_SUBCLASS))
		{
			for (SubClassHolder subClass : getSubClasses().values())
			{
				ps.setLong(1, subClass.getExp());
				ps.setLong(2, subClass.getSp());
				ps.setInt(3, subClass.getLevel());
				ps.setInt(4, subClass.getId());
				ps.setInt(5, getObjectId());
				ps.setInt(6, subClass.getClassIndex());
				ps.addBatch();
			}
			
			ps.executeBatch();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not store sub class data for " + getName() + ": " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves the current character effects and skill reuse data to the database.<br>
	 * This method handles both active buffs and pending skill reuses.<br>
	 * It prevents duplicate entries by clearing existing records before saving.
	 * @param storeEffects Determines whether active buff effects should be saved.
	 */
	@Override
	public void storeEffect(boolean storeEffects)
	{
		if (!PlayerConfig.STORE_SKILL_COOLTIME)
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection())
		{
			// Delete all current stored effects for char to avoid dupe.
			try (PreparedStatement delete = con.prepareStatement(DELETE_SKILL_SAVE))
			{
				delete.setInt(1, getObjectId());
				delete.setInt(2, _classIndex);
				delete.execute();
			}
			
			int buffIndex = 0;
			final List<Long> storedSkills = new ArrayList<>();
			final long currentTime = System.currentTimeMillis();
			
			// Store all effect data along with calulated remaining.
			// reuse delays for matching skills. 'restore_type'= 0.
			try (PreparedStatement statement = con.prepareStatement(ADD_SKILL_SAVE))
			{
				if (storeEffects)
				{
					for (BuffInfo info : getEffectList().getEffects())
					{
						if (info == null)
						{
							continue;
						}
						
						final Skill skill = info.getSkill();
						
						// Do not save heals.
						if (skill.getAbnormalType() == AbnormalType.LIFE_FORCE_OTHERS)
						{
							continue;
						}
						
						// Toggles are skipped, unless they are necessary to be always on.
						if (skill.isToggle() && !PlayerConfig.ALT_STORE_TOGGLES)
						{
							continue;
						}
						
						// Dances and songs are not kept in retail.
						if (skill.isDance() && !PlayerConfig.ALT_STORE_DANCES)
						{
							continue;
						}
						
						final long reuseHashCode = skill.getReuseHashCode();
						if (storedSkills.contains(reuseHashCode))
						{
							continue;
						}
						
						storedSkills.add(reuseHashCode);
						
						statement.setInt(1, getObjectId());
						statement.setInt(2, skill.getId());
						statement.setInt(3, skill.getLevel());
						statement.setInt(4, skill.getSubLevel());
						statement.setInt(5, info.getTime());
						
						final TimeStamp t = getSkillReuseTimeStamp(reuseHashCode);
						final long tStamp = (t != null) ? t.getStamp() : 0;
						final boolean tValid = (t != null) && (currentTime < tStamp);
						statement.setLong(6, (t != null) && tValid ? t.getReuse() : 0);
						statement.setLong(7, tValid ? tStamp : 0);
						statement.setInt(8, 0); // Store type 0, active buffs/debuffs.
						statement.setInt(9, _classIndex);
						statement.setInt(10, ++buffIndex);
						statement.addBatch();
					}
				}
				
				// Skills under reuse.
				for (Entry<Long, TimeStamp> ts : getSkillReuseTimeStamps().entrySet())
				{
					final long hash = ts.getKey();
					if (storedSkills.contains(hash))
					{
						continue;
					}
					
					final TimeStamp t = ts.getValue();
					if (t == null)
					{
						continue;
					}
					
					final long tStamp = t.getStamp();
					if (currentTime < tStamp)
					{
						storedSkills.add(hash);
						
						statement.setInt(1, getObjectId());
						statement.setInt(2, t.getSkillId());
						statement.setInt(3, t.getSkillLevel());
						statement.setInt(4, t.getSkillSubLevel());
						statement.setInt(5, -1);
						statement.setLong(6, t.getReuse());
						statement.setLong(7, tStamp);
						statement.setInt(8, 1); // Restore type 1, skill reuse.
						statement.setInt(9, _classIndex);
						statement.setInt(10, ++buffIndex);
						statement.addBatch();
					}
				}
				
				statement.executeBatch();
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not store char effect data: ", e);
		}
	}
	
	/**
	 * Saves the current item reuse delay data to the database.<br>
	 * This method clears existing records for the character and adds valid timestamps.<br>
	 * It ensures that only items with a future timestamp are persisted.
	 */
	private void storeItemReuseDelay()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps1 = con.prepareStatement(DELETE_ITEM_REUSE_SAVE);
			PreparedStatement ps2 = con.prepareStatement(ADD_ITEM_REUSE_SAVE))
		{
			final int objectId = getObjectId();
			ps1.setInt(1, objectId);
			ps1.execute();
			
			final long currentTime = System.currentTimeMillis();
			for (TimeStamp ts : getItemReuseTimeStamps().values())
			{
				if (ts == null)
				{
					continue;
				}
				
				final long tsStamp = ts.getStamp();
				if (currentTime < tsStamp)
				{
					ps2.setInt(1, objectId);
					ps2.setInt(2, ts.getItemId());
					ps2.setInt(3, ts.getItemObjectId());
					ps2.setLong(4, ts.getReuse());
					ps2.setLong(5, tsStamp);
					ps2.addBatch();
				}
			}
			
			ps2.executeBatch();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not store char item reuse data: ", e);
		}
	}
	
	/**
	 * Checks if the player is currently online.
	 * @return {@code true} if the player is online, {@code false} otherwise.
	 */
	public boolean isOnline()
	{
		return _isOnline;
	}
	
	/**
	 * Checks the current online status of the player.<br>
	 * Returns a value based on whether the client is connected or detached.
	 * @return {@code 1} if the player is online and connected, {@code 2} if the player is online but detached, and {@code 0} otherwise.
	 */
	public int isOnlineInt()
	{
		if (_isOnline && (_client != null))
		{
			return _client.isDetached() ? 2 : 1;
		}
		
		return 0;
	}
	
	/**
	 * Retrieves the {@code OfflineMode} of this player.
	 * @return the {@code OfflineMode} of this player.
	 */
	public OfflineMode getOfflineMode()
	{
		return _offlineMode;
	}
	
	/**
	 * Sets the internal flag to indicate that the player has entered the world.<br>
	 * This updates the {@code _enteredWorld} boolean value to {@code true}.
	 */
	public void setEnteredWorld()
	{
		_enteredWorld = true;
	}
	
	/**
	 * Checks if the player has successfully entered the game world.<br>
	 * Returns {@code true} if the player is currently in the world.<br>
	 * Returns {@code false} otherwise.
	 * @return a boolean indicating the entry status.
	 */
	public boolean hasEnteredWorld()
	{
		return _enteredWorld;
	}
	
	/**
	 * Checks if the player is currently inside a 7s dungeon.
	 * @return {@code true} if the player is in the dungeon, {@code false} otherwise.
	 */
	public boolean isIn7sDungeon()
	{
		return _isIn7sDungeon;
	}
	
	/**
	 * Adds a new {@code Skill} to the actor.<br>
	 * This method also registers the skill as a custom skill.
	 * @param newSkill The {@code Skill} object to be added.
	 * @return The successfully added {@code Skill} object.
	 */
	@Override
	public Skill addSkill(Skill newSkill)
	{
		addCustomSkill(newSkill);
		return super.addSkill(newSkill);
	}
	
	/**
	 * Adds a new {@code Skill} to the player.<br>
	 * This method updates the internal skill list and calculation sets.<br>
	 * If {@code store} is {@code true}, it also saves the change to the database.
	 * @param newSkill The {@code Skill} object to be added.
	 * @param store Whether to persist the new skill in the database.
	 * @return The {@code Skill} that was previously held at this position, or {@code null}.
	 */
	public Skill addSkill(Skill newSkill, boolean store)
	{
		// Add a skill to the Player _skills and its Func objects to the calculator set of the Player.
		final Skill oldSkill = addSkill(newSkill);
		
		// Add or update a Player skill in the character_skills table of the database.
		if (store)
		{
			storeSkill(newSkill, oldSkill, -1);
		}
		
		return oldSkill;
	}
	
	/**
	 * Removes a specific skill from the actor.<br>
	 * This method handles custom skills and determines whether to save the change.
	 * @param skill The {@code Skill} object to be removed.
	 * @param store A boolean indicating if the removal should be saved to the database.
	 * @return The {@code Skill} object that was removed.
	 */
	@Override
	public Skill removeSkill(Skill skill, boolean store)
	{
		removeCustomSkill(skill);
		return store ? removeSkill(skill) : super.removeSkill(skill, true);
	}
	
	/**
	 * Removes a specific skill from the actor.<br>
	 * This method handles custom skills and determines whether to save the change or cancel effects.
	 * @param skill The {@code Skill} object to be removed.
	 * @param store If {@code true}, it uses the internal removal logic; otherwise, it calls the superclass method.
	 * @param cancelEffect Determines if the effect of the skill should be cancelled upon removal.
	 * @return The resulting {@code Skill} object after the removal process.
	 */
	public Skill removeSkill(Skill skill, boolean store, boolean cancelEffect)
	{
		removeCustomSkill(skill);
		return store ? removeSkill(skill) : super.removeSkill(skill, cancelEffect);
	}
	
	/**
	 * Removes a specific skill from the character.<br>
	 * This method updates the database and removes associated shortcuts.
	 * @param skill The {@code Skill} object to be removed.
	 * @return The {@code Skill} that was removed, or {@code null} if no skill was found.
	 */
	public Skill removeSkill(Skill skill)
	{
		removeCustomSkill(skill);
		
		// Remove a skill from the Creature and its Func objects from calculator set of the Creature.
		final Skill oldSkill = super.removeSkill(skill, true);
		if (oldSkill != null)
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement(DELETE_SKILL_FROM_CHAR))
			{
				// Remove or update a Player skill from the character_skills table of the database.
				ps.setInt(1, oldSkill.getId());
				ps.setInt(2, getObjectId());
				ps.setInt(3, _classIndex);
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Error could not delete skill: " + e.getMessage(), e);
			}
		}
		
		if ((getTransformationId() > 0) || isCursedWeaponEquipped())
		{
			return oldSkill;
		}
		
		if (skill != null)
		{
			for (Shortcut sc : _shortcuts.getAllShortcuts())
			{
				final int skillId = skill.getId();
				if ((sc != null) && (sc.getId() == skillId) && (sc.getType() == ShortcutType.SKILL) && ((skillId < 3080) || (skillId > 3259)))
				{
					deleteShortcut(sc.getSlot(), sc.getPage());
				}
			}
		}
		
		return oldSkill;
	}
	
	/**
	 * Updates the character's skill data in the database.<br>
	 * It handles both updating an existing skill and adding a new one.<br>
	 * If {@code oldSkill} is provided, it updates the level of that specific skill.<br>
	 * If {@code oldSkill} is {@code null}, it adds the {@code newSkill} to the character.
	 * @param newSkill The {@code Skill} object containing the new level and sub-level data.
	 * @param oldSkill The existing {@code Skill} object to be updated, or {@code null} if adding a new skill.
	 * @param newClassIndex The index of the class for which the skill is being stored.
	 */
	private void storeSkill(Skill newSkill, Skill oldSkill, int newClassIndex)
	{
		final int classIndex = (newClassIndex > -1) ? newClassIndex : _classIndex;
		try (Connection con = DatabaseFactory.getConnection())
		{
			if ((oldSkill != null) && (newSkill != null))
			{
				try (PreparedStatement ps = con.prepareStatement(UPDATE_CHARACTER_SKILL_LEVEL))
				{
					ps.setInt(1, newSkill.getLevel());
					ps.setInt(2, newSkill.getSubLevel());
					ps.setInt(3, oldSkill.getId());
					ps.setInt(4, getObjectId());
					ps.setInt(5, classIndex);
					ps.execute();
				}
			}
			else if (newSkill != null)
			{
				try (PreparedStatement ps = con.prepareStatement(ADD_NEW_SKILLS))
				{
					ps.setInt(1, getObjectId());
					ps.setInt(2, newSkill.getId());
					ps.setInt(3, newSkill.getLevel());
					ps.setInt(4, newSkill.getSubLevel());
					ps.setInt(5, classIndex);
					ps.execute();
				}
			}
			// else
			// {
			// LOGGER.warning("Could not store new skill, it's null!");
			// }
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error could not store char skills: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves a list of new {@code Skill} objects to the database.<br>
	 * This method uses a batch process to update the character's skills.<br>
	 * It identifies the correct class index using the provided value or the default.
	 * @param newSkills The list of {@code Skill} objects to be saved.
	 * @param newClassIndex The index of the class for these skills, or -1 to use the current one.
	 */
	private void storeSkills(List<Skill> newSkills, int newClassIndex)
	{
		if (newSkills.isEmpty())
		{
			return;
		}
		
		final int classIndex = (newClassIndex > -1) ? newClassIndex : _classIndex;
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(ADD_NEW_SKILLS))
		{
			for (Skill addSkill : newSkills)
			{
				ps.setInt(1, getObjectId());
				ps.setInt(2, addSkill.getId());
				ps.setInt(3, addSkill.getLevel());
				ps.setInt(4, addSkill.getSubLevel());
				ps.setInt(5, classIndex);
				ps.addBatch();
			}
			
			ps.executeBatch();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.WARNING, "Error could not store char skills: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Loads the player's skills from the database.<br>
	 * It populates the {@code Skill} objects for the character.<br>
	 * This method also validates skills against the skill tree and restores dual class skills.
	 */
	private void restoreSkills()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(RESTORE_SKILLS_FOR_CHAR))
		{
			// Retrieve all skills of this Player from the database.
			final int objectId = getObjectId();
			ps.setInt(1, objectId);
			ps.setInt(2, _classIndex);
			final List<Skill> outdatedSkills = new ArrayList<>();
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					final int id = rs.getInt("skill_id");
					final int level = rs.getInt("skill_level");
					final int subLevel = rs.getInt("skill_sub_level");
					
					// Create a Skill object for each record.
					Skill skill = SkillData.getInstance().getSkillQuietly(id, level, subLevel);
					if (skill == null)
					{
						// The stored level is no longer defined, fall back to the max level.
						final int maxLevel = SkillData.getInstance().getMaxLevel(id);
						if ((maxLevel > 0) && (level > maxLevel))
						{
							skill = SkillData.getInstance().getSkillQuietly(id, maxLevel, subLevel);
						}
					}
					
					if (skill == null)
					{
						LOGGER.warning("Skipped null skill Id: " + id + " Level: " + level + " while restoring player skills for playerObjId: " + objectId);
						continue;
					}
					
					// The stored level is no longer defined, repair the record to avoid the same lookup failing on every restore.
					if (skill.getLevel() != level)
					{
						outdatedSkills.add(skill);
					}
					
					// Add the Skill object to the Creature _skills and its Func objects to the calculator set of the Creature.
					addSkill(skill);
					
					if (GeneralConfig.SKILL_CHECK_ENABLE && (!isGM() || GeneralConfig.SKILL_CHECK_GM) && !SkillTreeData.getInstance().isSkillAllowed(this, skill))
					{
						PunishmentManager.handleIllegalPlayerAction(this, "Player " + getName() + " has invalid skill " + skill.getName() + " (" + skill.getId() + "/" + skill.getLevel() + "), class:" + ClassListData.getInstance().getClass(getPlayerClass()).getClassName(), IllegalActionPunishmentType.BROADCAST);
						if (GeneralConfig.SKILL_CHECK_REMOVE)
						{
							removeSkill(skill);
						}
					}
				}
			}
			
			// Store the repaired records, so the missing levels are not looked up again.
			if (!outdatedSkills.isEmpty())
			{
				try (PreparedStatement updateStatement = con.prepareStatement(UPDATE_CHARACTER_SKILL_LEVEL))
				{
					for (Skill skill : outdatedSkills)
					{
						updateStatement.setInt(1, skill.getLevel());
						updateStatement.setInt(2, skill.getSubLevel());
						updateStatement.setInt(3, skill.getId());
						updateStatement.setInt(4, objectId);
						updateStatement.setInt(5, _classIndex);
						updateStatement.addBatch();
					}
					
					updateStatement.executeBatch();
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not restore character " + this + " skills: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Restores active skill effects for the character from the database.<br>
	 * This method handles skills that were still in effect or under reuse delay upon logout.<br>
	 * It applies the remaining time and updates the timestamps for each valid skill.
	 */
	@Override
	public void restoreEffects()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(RESTORE_SKILL_SAVE))
		{
			final int objectId = getObjectId();
			ps.setInt(1, objectId);
			ps.setInt(2, _classIndex);
			try (ResultSet rs = ps.executeQuery())
			{
				final long currentTime = System.currentTimeMillis();
				while (rs.next())
				{
					final Skill skill = SkillData.getInstance().getSkill(rs.getInt("skill_id"), rs.getInt("skill_level"), rs.getInt("skill_sub_level"));
					if (skill == null)
					{
						continue;
					}
					
					final long systime = rs.getLong("systime");
					final long time = systime - currentTime;
					if (time > 10)
					{
						disableSkill(skill, time);
						addTimeStamp(skill, rs.getLong("reuse_delay"), systime);
					}
					
					// Restore Type 1 The remaning skills lost effect upon logout but were still under a high reuse delay.
					if (rs.getInt("restore_type") > 0)
					{
						continue;
					}
					
					// Restore Type 0 These skill were still in effect on the character upon logout.
					// Some of which were self casted and might still have had a long reuse delay which also is restored.
					skill.applyEffects(this, this, false, rs.getInt("remaining_time"));
				}
			}
			
			// Remove previously restored skills.
			try (PreparedStatement delete = con.prepareStatement(DELETE_SKILL_SAVE))
			{
				delete.setInt(1, objectId);
				delete.setInt(2, _classIndex);
				delete.executeUpdate();
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not restore " + this + " active effect data: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Restores the item reuse delay data from the database.<br>
	 * This method updates items in the inventory or warehouse with their saved cooldowns.<br>
	 * It also clears the temporary save records for this object after processing.
	 */
	private void restoreItemReuse()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(RESTORE_ITEM_REUSE_SAVE);
			PreparedStatement delete = con.prepareStatement(DELETE_ITEM_REUSE_SAVE);)
		{
			final int objectId = getObjectId();
			ps.setInt(1, objectId);
			try (ResultSet rs = ps.executeQuery())
			{
				final long currentTime = System.currentTimeMillis();
				while (rs.next())
				{
					final int itemId = rs.getInt("itemId");
					final long reuseDelay = rs.getLong("reuseDelay");
					final long systime = rs.getLong("systime");
					if ((systime - currentTime) <= 10)
					{
						continue;
					}
					
					// Using item Id
					Item item = _inventory.getItemByItemId(itemId);
					if (item == null)
					{
						item = getWarehouse().getItemByItemId(itemId);
					}
					
					if (item != null)
					{
						if (item.getReuseDelay() > 0)
						{
							addTimeStampItem(item, reuseDelay, systime);
						}
					}
					else // The item is used up, the other items of its group still have to wait.
					{
						final ItemTemplate template = ItemData.getInstance().getTemplate(itemId);
						if ((template != null) && (template.getSharedReuseGroup() > 0))
						{
							// Item ids never collide with object ids.
							getItemReuseTimeStamps().put(itemId, new TimeStamp(template, reuseDelay, systime));
						}
					}
				}
			}
			
			// Delete item reuse.
			delete.setInt(1, objectId);
			delete.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not restore " + this + " Item Reuse data: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves the hennas of this player.
	 * @return the {@code HennaList} of this player.
	 */
	public HennaList getHennaList()
	{
		return _hennas;
	}
	
	/**
	 * Saves the current state of the player to the database.<br>
	 * This method calls {@code storeMe()} and {@code storeRecommendations()}.<br>
	 * If {@code GeneralConfig.UPDATE_ITEMS_ON_CHAR_STORE} is true, it also updates the inventory, warehouse, and freight databases.
	 */
	public void autoSave()
	{
		storeMe();
		storeRecommendations(false);
		
		if (GeneralConfig.UPDATE_ITEMS_ON_CHAR_STORE)
		{
			getInventory().updateDatabase();
			getWarehouse().updateDatabase();
			getFreight().updateDatabase();
		}
	}
	
	/**
	 * Checks if the player is allowed to log out at this moment.<br>
	 * This method verifies several conditions such as active item requests, class changes, and event registrations.<br>
	 * It returns {@code false} if any restriction prevents the logout.
	 * @return {@code true} if the player can log out, or {@code false} otherwise.
	 */
	public boolean canLogout()
	{
		if (_subclassLock)
		{
			LOGGER.warning("Player " + getName() + " tried to restart/logout during class change.");
			return false;
		}
		
		if ((_activeEnchantItemId != ID_NONE) || (_activeEnchantAttrItemId != ID_NONE))
		{
			return false;
		}
		
		if (AttackStanceTaskManager.getInstance().hasAttackStanceTask(this) && !(isGM() && GeneralConfig.GM_RESTART_FIGHTING))
		{
			sendPacket(SystemMessageId.YOU_CANNOT_EXIT_THE_GAME_WHILE_IN_COMBAT);
			return false;
		}
		
		if (isRegisteredOnEvent())
		{
			sendMessage("A superior power doesn't allow you to leave.");
			return false;
		}
		
		// Prevent players who are currently participating in a festival from logging out; otherwise, notify their party members that they are no longer participants.
		if (isFestivalParticipant())
		{
			if (SevenSignsFestival.getInstance().isFestivalInitialized())
			{
				sendMessage("You cannot log out while you are a participant in a Festival.");
				return false;
			}
			
			if (isInParty())
			{
				_party.broadcastPacket(new SystemMessage(getName() + " has been removed from the upcoming Festival."));
			}
		}
		
		return true;
	}
	
	/**
	 * Determines if the specified attacker is allowed to auto-attack this entity.<br>
	 * This method checks various conditions including visibility, targetable status, and friendship.<br>
	 * It also evaluates party membership, clan relations, siege rules, and zone restrictions.
	 * @param attacker The {@code Creature} attempting to perform the attack.
	 * @return {@code true} if the attack is permitted; {@code false} otherwise.
	 */
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		if (attacker == null)
		{
			return false;
		}
		
		// Invisible GM players should not be attackable.
		if (isInvisible() && isGM())
		{
			return false;
		}
		
		// Check if the attacker isn't the Player Pet.
		if ((attacker == this) || (attacker == _summon))
		{
			return false;
		}
		
		// Friendly mobs do not attack players.
		if (attacker instanceof FriendlyMob)
		{
			return false;
		}
		
		// Check if the attacker is a Monster.
		if (attacker.isMonster())
		{
			return true;
		}
		
		// is AutoAttackable if both players are in the same duel and the duel is still going on
		final Player attackerPlayer = attacker.asPlayer();
		if (attacker.isPlayable() && (_duelState == Duel.DUELSTATE_DUELLING) && (getDuelId() == attackerPlayer.getDuelId()))
		{
			return true;
		}
		
		// Check if the attacker is not in the same party. NOTE: Party checks goes before oly checks in order to prevent patry member autoattack at oly.
		if (isInParty() && _party.getMembers().contains(attacker))
		{
			return false;
		}
		
		// Check if the attacker is in olympia and olympia start.
		if (attacker.isPlayer() && attackerPlayer.isInOlympiadMode())
		{
			return _inOlympiadMode && _olympiadStart && (attacker.asPlayer().getOlympiadGameId() == getOlympiadGameId());
		}
		
		// Check if the attacker is in an event.
		if (isOnEvent())
		{
			return isOnSoloEvent() || (getTeam() != attacker.getTeam());
		}
		
		// Check if the attacker is a Playable.
		if (attacker.isPlayable())
		{
			if (isInsideZone(ZoneId.PEACE) || isInsideZone(ZoneId.NO_PVP))
			{
				return false;
			}
			
			// Get Player
			final Clan clan = getClan();
			final Clan attackerClan = attackerPlayer.getClan();
			if ((clan != null) && (attackerClan != null))
			{
				if (clan != attackerClan)
				{
					final Siege siege = SiegeManager.getInstance().getSiege(getX(), getY(), getZ());
					if (siege != null)
					{
						// Check if a siege is in progress and if attacker and the Player aren't in the Defender clan.
						if (siege.checkIsDefender(attackerClan) && siege.checkIsDefender(clan))
						{
							return false;
						}
						
						// Check if a siege is in progress and if attacker and the Player aren't in the Attacker clan.
						if (siege.checkIsAttacker(attackerClan) && siege.checkIsAttacker(clan))
						{
							// If first mid victory is achieved, attackers can attack attackers.
							final Castle castle = CastleManager.getInstance().getCastleById(_siegeSide);
							return (castle != null) && castle.isFirstMidVictory();
						}
					}
				}
				
				// Check if clan is at war.
				if ((getWantsPeace() == 0) && (attackerPlayer.getWantsPeace() == 0) && !isAcademyMember() && clan.isAtWarWith(attackerPlayer.getClanId()) && attackerClan.isAtWarWith(getClanId()))
				{
					return true;
				}
			}
			
			// Enemies leaving the battlefield keep their siege status.
			if (isSiegeEnemy(attackerPlayer))
			{
				return true;
			}
			
			// Check if the Player is in an arena, but NOT siege zone. NOTE: This check comes before clan/ally checks, but after party checks.
			// This is done because in arenas, clan/ally members can autoattack if they are not in party.
			if ((isInsideZone(ZoneId.PVP) && attackerPlayer.isInsideZone(ZoneId.PVP)) && !(isInsideZone(ZoneId.SIEGE) && attackerPlayer.isInsideZone(ZoneId.SIEGE)))
			{
				return true;
			}
			
			// Check if the attacker is not in the same clan.
			if ((clan != null) && clan.isMember(attacker.getObjectId()))
			{
				return false;
			}
			
			// Check if the attacker is not in the same ally.
			if (attacker.isPlayer() && (getAllyId() != 0) && (getAllyId() == attackerPlayer.getAllyId()))
			{
				return false;
			}
			
			// Now check again if the Player is in pvp zone, but this time at siege PvP zone, applying clan/ally checks.
			if (isInsideZone(ZoneId.PVP) && attackerPlayer.isInsideZone(ZoneId.PVP) && isInsideZone(ZoneId.SIEGE) && attackerPlayer.isInsideZone(ZoneId.SIEGE))
			{
				return true;
			}
			
			if (FactionSystemConfig.FACTION_SYSTEM_ENABLED && ((isGood() && attackerPlayer.isEvil()) || (isEvil() && attackerPlayer.isGood())))
			{
				return true;
			}
		}
		
		if ((attacker instanceof Defender) && (_clan != null))
		{
			final Siege siege = SiegeManager.getInstance().getSiege(this);
			return (siege != null) && siege.checkIsAttacker(_clan);
		}
		
		if (attacker instanceof Guard)
		{
			if (FactionSystemConfig.FACTION_SYSTEM_ENABLED && FactionSystemConfig.FACTION_GUARDS_ENABLED && ((_isGood && attacker.asNpc().getTemplate().isClan(FactionSystemConfig.FACTION_EVIL_TEAM_NAME)) || (_isEvil && attacker.asNpc().getTemplate().isClan(FactionSystemConfig.FACTION_GOOD_TEAM_NAME))))
			{
				return true;
			}
			
			return (getKarma() > 0); // Guards attack only PK players.
		}
		
		// Check if the Player has Karma.
		if ((getKarma() > 0) || (_pvpFlag > 0))
		{
			return true;
		}
		
		return false;
	}
	
	/**
	 * Validates if a skill can be used by the actor.<br>
	 * This method checks various conditions such as player state, cooldowns, and requirements.<br>
	 * It handles logic for toggle skills, stance-based magic, and target validation.<br>
	 * If all conditions are met, it notifies the AI to begin casting.
	 * @param skill The {@code Skill} object to be used.
	 * @param item The {@code Item} being used with the skill, or {@code null}.
	 * @param forceUse Whether to force the use of the skill.
	 * @param dontMove Whether to prevent movement during the action.
	 * @return {@code true} if the skill can be cast; {@code false} otherwise.
	 */
	@Override
	public boolean useMagic(Skill skill, Item item, boolean forceUse, boolean dontMove)
	{
		// Passive skills cannot be used.
		if (skill.isPassive())
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Formal Wear allows no skills and no skill casting items.
		final Item formalWear = getInventory().getPaperdollItem(Inventory.PAPERDOLL_CHEST);
		if ((formalWear != null) && (formalWear.getTemplate().getBodyPart() == BodyPart.ALLDRESS))
		{
			sendPacket(SystemMessageId.WHILE_DRESSED_IN_FORMAL_WEAR_YOU_CAN_T_USE_ITEMS_THAT_REQUIRE_ALL_SKILLS_AND_CASTING_OPERATIONS);
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// If Alternate rule Karma punishment is set to true, forbid skill Return to player with Karma.
		if (!PlayerConfig.ALT_GAME_KARMA_PLAYER_CAN_TELEPORT && (getKarma() > 0) && skill.hasEffectType(EffectType.TELEPORT))
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Players mounted on pets cannot use any toggle skills.
		if (skill.isToggle() && isMounted())
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Wyvern riders cannot use character skills, only the Wyvern Breath and Wyvern Aegis, items such as potions still work.
		if ((item == null) && (_mountType == MountType.WYVERN))
		{
			final int skillId = skill.getId();
			if ((skillId != CommonSkill.WYVERN_BREATH.getId()) && (skillId != CommonSkill.WYVERN_AEGIS.getId()))
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
		}
		
		// Riders use basic attacks but no physical skills, items such as potions still work.
		if ((item == null) && skill.isPhysical() && isMounted())
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Nor offensive skills, except the ones of the mount.
		if (isMounted() && skill.hasNegativeEffect() && (!isGM() || GeneralConfig.GM_SKILL_RESTRICTION))
		{
			final int skillId = skill.getId();
			if (!MountEnabledSkillList.contains(skillId))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.S1_CANNOT_BE_USED_DUE_TO_UNSUITABLE_TERMS);
				sm.addSkillName(skillId);
				sendPacket(sm);
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
		}
		
		// ************************************* Check Player State *******************************************
		
		// Abnormal effects(ex : Stun, Sleep...) are checked in Creature useMagic().
		if (!skill.canCastWhileDisabled() && (isOutOfControl() || isParalyzed() || isStunned() || isSleeping()))
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Check if the player is dead.
		if (isDead())
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Check if fishing and trying to use non-fishing skills.
		if (_fishing && !skill.hasEffectType(EffectType.FISHING, EffectType.FISHING_START))
		{
			sendPacket(SystemMessageId.ONLY_FISHING_SKILLS_MAY_BE_USED_AT_THIS_TIME);
			return false;
		}
		
		// Pumping and reeling are refused here, so that no reuse delay is applied when there is no fish to fight.
		if ((_fishCombat == null) && skill.hasEffectType(EffectType.FISHING))
		{
			if (skill.getId() == CommonSkill.PUMPING.getId())
			{
				sendPacket(SystemMessageId.YOU_MAY_ONLY_USE_THE_PUMPING_SKILL_WHILE_YOU_ARE_FISHING);
			}
			else
			{
				sendPacket(SystemMessageId.YOU_MAY_ONLY_USE_THE_REELING_SKILL_WHILE_YOU_ARE_FISHING);
			}
			
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		if (_observerMode.isActive())
		{
			sendPacket(SystemMessageId.OBSERVERS_CANNOT_PARTICIPATE);
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		if (isSkillDisabled(skill))
		{
			final SystemMessage sm;
			final long skillHashCode = skill.getReuseHashCode();
			if (hasSkillReuse(skillHashCode))
			{
				final int remainingTime = (int) (TimeUtil.roundUpToSecond(getSkillRemainingReuseTime(skillHashCode)) / 1000);
				final int hours = remainingTime / 3600;
				final int minutes = (remainingTime % 3600) / 60;
				final int seconds = (remainingTime % 60);
				if (hours > 0)
				{
					sm = new SystemMessage(SystemMessageId.THERE_ARE_S2_HOUR_S_S3_MINUTE_S_AND_S4_SECOND_S_REMAINING_IN_S1_S_RE_USE_TIME);
					sm.addSkillName(skill);
					sm.addInt(hours);
					sm.addInt(minutes);
				}
				else if (minutes > 0)
				{
					sm = new SystemMessage(SystemMessageId.THERE_ARE_S2_MINUTE_S_S3_SECOND_S_REMAINING_IN_S1_S_RE_USE_TIME);
					sm.addSkillName(skill);
					sm.addInt(minutes);
				}
				else
				{
					sm = new SystemMessage(SystemMessageId.THERE_ARE_S2_SECOND_S_REMAINING_IN_S1_S_RE_USE_TIME);
					sm.addSkillName(skill);
				}
				
				sm.addInt(seconds);
			}
			else
			{
				sm = new SystemMessage(SystemMessageId.S1_IS_NOT_AVAILABLE_AT_THIS_TIME_BEING_PREPARED_FOR_REUSE);
				sm.addSkillName(skill);
			}
			
			sendPacket(sm);
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Check if the caster is sitting.
		if (_waitTypeSitting)
		{
			sendPacket(SystemMessageId.YOU_CANNOT_MOVE_WHILE_SITTING);
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Check if the skill type is toggle and disable it, unless the toggle is necessary to be on.
		if (skill.isToggle())
		{
			final int skillId = skill.getId();
			if (isAffectedBySkill(skillId))
			{
				if (!skill.isNecessaryToggle())
				{
					stopSkillEffects(SkillFinishType.REMOVED, skillId);
					disableSkill(skill, 1000);
				}
				
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			final int toggleGroupId = skill.getToggleGroupId();
			if (toggleGroupId > 0)
			{
				getEffectList().stopAllTogglesOfGroup(toggleGroupId);
			}
		}
		
		// Check if the player uses "Fake Death" skill.
		// Note: do not check this before TOGGLE reset
		if (isFakeDeath())
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Create and set a WorldObject containing the target of the skill.
		final Location worldPosition = _currentSkillWorldPosition;
		final TargetType sklTargetType = skill.getTargetType();
		if ((sklTargetType == TargetType.GROUND) && (worldPosition == null))
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Check the validity of the target.
		final WorldObject target = skill.getTarget(this, forceUse, dontMove, true);
		if (target == null)
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Skills can be used on walls and doors only during siege.
		if (target.isDoor())
		{
			final Door door = target.asDoor();
			
			// A door that is locked after closing cannot be opened yet.
			if (door.isReopenLocked())
			{
				sendPacket(SystemMessageId.THIS_DOOR_CANNOT_BE_UNLOCKED);
				return false;
			}
			
			if (door.isInsideZone(ZoneId.SIEGE))
			{
				// Check if the door belongs to a castle and if the siege is in progress.
				final Castle castle = door.getCastle();
				if ((castle != null) && (castle.getResidenceId() > 0) && !castle.getSiege().isInProgress())
				{
					sendPacket(SystemMessageId.INVALID_TARGET);
					return false;
				}
				
				// Check if the door belongs to a fort and if the siege is in progress.
				final Fort fort = door.getFort();
				if ((fort != null) && (fort.getResidenceId() > 0) && (!fort.getSiege().isInProgress() || !door.isShowHp()))
				{
					sendPacket(SystemMessageId.INVALID_TARGET);
					return false;
				}
			}
			else if (sklTargetType != TargetType.DOOR_TREASURE)
			{
				sendPacket(SystemMessageId.INVALID_TARGET);
				return false;
			}
		}
		
		// Are the target and the player in the same duel?
		if (_isInDuel && target.isPlayable())
		{
			// Get Player
			final Player cha = target.asPlayer();
			if (cha.getDuelId() != getDuelId())
			{
				sendMessage("You cannot do this while duelling.");
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
		}
		
		// Check if all casting conditions are completed.
		if (!skill.checkCondition(this, target))
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			
			// Upon failed conditions, next action is called.
			final NextActionType nextAction = skill.getNextAction();
			if ((nextAction != NextActionType.NONE) && (target != this) && target.isAutoAttackable(this))
			{
				final Intention nextIntention = getAI().getNextIntention();
				if ((nextIntention == null) || (nextIntention != Intention.MOVE_TO))
				{
					if (nextAction == NextActionType.ATTACK)
					{
						getAI().setIntentionAttack(target);
					}
					else if (nextAction == NextActionType.CAST)
					{
						getAI().setIntentionCast(skill, target, null, false, false);
					}
				}
			}
			
			return false;
		}
		
		// ************************************* Check Skill Type *******************************************
		
		// Check if this is bad magic skill.
		if (skill.hasNegativeEffect())
		{
			if (isInsidePeaceZone(this, target) && !getAccessLevel().allowPeaceAttack())
			{
				// If Creature or target is in a peace zone, send a system message TARGET_IN_PEACEZONE a Server->Client packet ActionFailed.
				sendPacket(SystemMessageId.YOU_MAY_NOT_ATTACK_THIS_TARGET_IN_A_PEACEFUL_ZONE);
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			if (_inOlympiadMode && !_olympiadStart)
			{
				// If Player is in Olympia and the match isn't already start, send a Server->Client packet ActionFailed.
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			if (isSiegeFriend(target))
			{
				if (TerritoryWarManager.getInstance().isTWInProgress())
				{
					sendPacket(SystemMessageId.YOU_CANNOT_FORCE_ATTACK_A_MEMBER_OF_THE_SAME_TERRITORY);
				}
				else
				{
					sendPacket(SystemMessageId.FORCE_ATTACK_IS_IMPOSSIBLE_AGAINST_A_TEMPORARY_ALLIED_MEMBER_DURING_A_SIEGE);
				}
				
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			if (!target.canBeAttacked() && !getAccessLevel().allowPeaceAttack() && !target.isDoor())
			{
				// If target is not attackable, send a Server->Client packet ActionFailed.
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			// Check for Event Mob's
			if ((target instanceof EventMonster) && ((EventMonster) target).eventSkillAttackBlocked())
			{
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			// Check if a Forced ATTACK is in progress on non-attackable target.
			if (!target.isAutoAttackable(this) && !forceUse && (sklTargetType != TargetType.SELF) && (sklTargetType != TargetType.GROUND) && (sklTargetType != TargetType.DOOR_TREASURE) && (skill.getAffectScope() == AffectScope.SINGLE))
			{
				// Send a Server->Client packet ActionFailed to the Player.
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
			
			// Check if the target is in the skill cast range.
			if (dontMove)
			{
				// Calculate the distance between the Player and the target.
				if (sklTargetType == TargetType.GROUND)
				{
					if (!isInsideRadius2D(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), skill.getCastRange() + getTemplate().getCollisionRadius()))
					{
						// Send a System Message to the caster.
						sendPacket(SystemMessageId.YOUR_TARGET_IS_OUT_OF_RANGE);
						
						// Send a Server->Client packet ActionFailed to the Player.
						sendPacket(ActionFailed.STATIC_PACKET);
						return false;
					}
				}
				else if ((skill.getCastRange() > 0) && !isInsideRadius2D(target, skill.getCastRange() + getTemplate().getCollisionRadius()))
				{
					// Send a System Message to the caster.
					sendPacket(SystemMessageId.YOUR_TARGET_IS_OUT_OF_RANGE);
					
					// Send a Server->Client packet ActionFailed to the Player.
					sendPacket(ActionFailed.STATIC_PACKET);
					return false;
				}
			}
		}
		
		// Check if the skill is a good magic, target is a monster and if force attack is set, if not then we don't want to cast.
		if ((skill.getEffectPoint() > 0) && target.isMonster() && !forceUse)
		{
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// Check if this is a Pvp skill and target isn't a non-flagged/non-karma player.
		if ((sklTargetType != TargetType.SELF) && (sklTargetType != TargetType.GROUND) && (skill.getAffectScope() == AffectScope.SINGLE) && target.isPlayable() && !getAccessLevel().allowPeaceAttack() && !checkPvpSkill(target, skill))
		{
			// Send a System Message to the player.
			sendPacket(SystemMessageId.THAT_IS_AN_INCORRECT_TARGET);
			
			// Send a Server->Client packet ActionFailed to the player.
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		// GeoData Los Check here
		if (skill.getCastRange() > 0)
		{
			if (sklTargetType == TargetType.GROUND)
			{
				if (!GeoEngine.getInstance().canSeeTarget(this, worldPosition))
				{
					sendPacket(SystemMessageId.CANNOT_SEE_TARGET);
					sendPacket(ActionFailed.STATIC_PACKET);
					return false;
				}
			}
			else if (!GeoEngine.getInstance().canSeeTarget(this, target))
			{
				sendPacket(SystemMessageId.CANNOT_SEE_TARGET);
				sendPacket(ActionFailed.STATIC_PACKET);
				return false;
			}
		}
		
		if ((skill.getFlyType() == FlyType.CHARGE) && !GeoEngine.getInstance().canMoveToTarget(getX(), getY(), getZ(), target.getX(), target.getY(), target.getZ(), getInstanceWorld()))
		{
			sendPacket(SystemMessageId.THE_TARGET_IS_LOCATED_WHERE_YOU_CANNOT_CHARGE);
			return false;
		}
		
		// If a skill is currently being used, queue this one if this is not the same.
		// In case of double casting, check if both slots are occupied, then queue skill.
		if ((!skill.canDoubleCast() && (isAttackingNow() || isCastingNow(SkillCaster::isAnyNormalType))) || (isCastingNow(s -> s.getCastingType() == SkillCastingType.NORMAL) && isCastingNow(s -> s.getCastingType() == SkillCastingType.NORMAL_SECOND)))
		{
			// Do not queue skill if called by an item.
			if (item == null)
			{
				// Create a new SkillUseHolder object and queue it in the player _queuedSkill.
				setQueuedSkill(skill, item, forceUse, dontMove);
			}
			
			sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		if (_queuedSkill != null)
		{
			setQueuedSkill(null, null, false, false);
		}
		
		// Notify the AI with CAST and target.
		getAI().setIntentionCast(skill, target, item, forceUse, dontMove);
		return true;
	}
	
	/**
	 * Checks if a specific player is part of the current party.<br>
	 * This method verifies membership within both standard and command channels.
	 * @param looterId The unique identifier of the player to check.
	 * @return {@code true} if the player is in the party, {@code false} otherwise.
	 */
	public boolean isInLooterParty(int looterId)
	{
		final Player looter = World.getPlayer(looterId);
		
		// If Player is in a CommandChannel.
		if (isInParty() && _party.isInCommandChannel() && (looter != null))
		{
			return _party.getCommandChannel().getMembers().contains(looter);
		}
		
		return isInParty() && (looter != null) && _party.getMembers().contains(looter);
	}
	
	/**
	 * Checks if a specific skill can be used against a target object.<br>
	 * This method validates rules for debuffs, PvP restrictions, and zone types.<br>
	 * It ensures that friendly fire or peaceful player interactions are handled correctly.
	 * @param target The {@code WorldObject} being targeted by the skill.
	 * @param skill The {@code Skill} object to be validated.
	 * @return {@code true} if the skill can be used, {@code false} otherwise.
	 */
	public boolean checkPvpSkill(WorldObject target, Skill skill)
	{
		if ((skill == null) || (target == null))
		{
			return false;
		}
		
		if (!target.isPlayable())
		{
			return true;
		}
		
		if (skill.isDebuff() || skill.hasEffectType(EffectType.STEAL_ABNORMAL) || skill.hasNegativeEffect())
		{
			final Player targetPlayer = target.asPlayer();
			if ((targetPlayer == null) || (this == target))
			{
				return false;
			}
			
			// Duel
			if (isInDuel() && targetPlayer.isInDuel() && (getDuelId() == targetPlayer.getDuelId()))
			{
				return true;
			}
			
			// Olympiad
			if (isInOlympiadMode() && targetPlayer.isInOlympiadMode() && (getOlympiadGameId() == targetPlayer.getOlympiadGameId()))
			{
				return true;
			}
			
			// Peace Zone
			if (target.isInsideZone(ZoneId.PEACE))
			{
				return false;
			}
			
			// PvP Skills
			final byte targetPvpFlag = targetPlayer.getPvpFlag();
			final int targetKarma = targetPlayer.getKarma();
			if (skill.isPvPOnly() && ((targetPvpFlag == 0) && (targetKarma == 0)) && !isInsideZone(ZoneId.PVP) && !isInsideZone(ZoneId.SIEGE))
			{
				return false;
			}
			
			// Siege
			if (isSiegeFriend(targetPlayer))
			{
				sendPacket(SystemMessageId.FORCE_ATTACK_IS_IMPOSSIBLE_AGAINST_A_TEMPORARY_ALLIED_MEMBER_DURING_A_SIEGE);
				return false;
			}
			
			final boolean isCtrlPressed = (_currentSkill != null) && _currentSkill.isCtrlPressed();
			
			// Party
			if ((isInParty() && targetPlayer.isInParty()) //
				&& ((getParty().getLeader() == targetPlayer.getParty().getLeader()) || ((_party.getCommandChannel() != null) && _party.getCommandChannel().containsPlayer(targetPlayer))))
			{
				return (skill.getEffectRange() > 0) && isCtrlPressed && (getTarget() == target) && skill.isDamage();
			}
			
			// You can debuff anyone except party members while in an arena...
			if (isInsideZone(ZoneId.PVP) && targetPlayer.isInsideZone(ZoneId.PVP))
			{
				return true;
			}
			
			final Clan tClan = targetPlayer.getClan();
			if ((_clan != null) && (tClan != null))
			{
				if (_clan.isAtWarWith(tClan.getId()) && tClan.isAtWarWith(_clan.getId()))
				{
					// Always return true at war.
					return true;
				}
				else if ((getClanId() == targetPlayer.getClanId()) || ((getAllyId() > 0) && (getAllyId() == targetPlayer.getAllyId())))
				{
					// Check if skill can do dmg.
					return (skill.getEffectRange() > 0) && isCtrlPressed && (getTarget() == target) && skill.isDamage();
				}
			}
			
			// On retail, it is impossible to debuff a "peaceful" player.
			if ((targetPvpFlag == 0) && (targetKarma == 0))
			{
				// Check if skill can do dmg.
				return (skill.getEffectRange() > 0) && isCtrlPressed && (getTarget() == target) && skill.isDamage();
			}
			
			return (targetPvpFlag > 0) || (targetKarma > 0);
		}
		
		return true;
	}
	
	/**
	 * Checks if the player belongs to a mage class.<br>
	 * This method calls {@code getPlayerClass()} and verifies its type.
	 * @return {@code true} if the character is a mage, {@code false} otherwise.
	 */
	public boolean isMageClass()
	{
		return getPlayerClass().isMage();
	}
	
	/**
	 * Checks if the player is currently riding a mount.<br>
	 * Returns {@code true} if the player has a mount equipped.<br>
	 * Returns {@code false} if the player is not on a mount.
	 * @return {@code true} if mounted, {@code false} otherwise.
	 */
	public boolean isMounted()
	{
		return _mountType != MountType.NONE;
	}
	
	/**
	 * Checks if the character is currently in a state where landing is prohibited.<br>
	 * This happens in no landing zones or during active sieges for non-owners.
	 * @return {@code true} if landing is restricted, {@code false} otherwise.
	 */
	public boolean checkLandingState()
	{
		// Check if char is in a no landing zone.
		if (isInsideZone(ZoneId.NO_LANDING))
		{
			return true;
		}
		else
		// If this is a castle that is currently being sieged, and the rider is NOT a castle owner.
		// he cannot land.
		// Castle owner is the leader of the clan that owns the castle where the pc is.
		if (isInsideZone(ZoneId.SIEGE) && ((getClan() == null) || (CastleManager.getInstance().getCastle(this) != CastleManager.getInstance().getCastleByOwner(getClan())) || (this != getClan().getLeader().getPlayer())))
		{
			return true;
		}
		
		return false;
	}
	
	// Returns false if the change of mount type fails.
	/**
	 * Sets the mount information for the player.<br>
	 * This method updates the mount type, NPC ID, and level.<br>
	 * It also adjusts flying status and skills based on the mount type.
	 * @param npcId The unique identifier of the mount NPC.
	 * @param npcLevel The level of the mount NPC.
	 */
	public void setMount(int npcId, int npcLevel)
	{
		final MountType type = MountType.findByNpcId(npcId);
		switch (type)
		{
			case NONE: // None
			{
				if (isFlying())
				{
					removeSkill(CommonSkill.WYVERN_BREATH.getSkill().getId(), false);
					setFlying(false);
					sendSkillList();
				}
				break;
			}
			case WYVERN: // Wyvern
			{
				setFlying(true);
				addSkill(CommonSkill.WYVERN_BREATH.getSkill(), false);
				sendSkillList();
				break;
			}
		}
		
		_mountType = type;
		_mountNpcId = npcId;
		_mountLevel = npcLevel;
	}
	
	/**
	 * Retrieves the current mount type of the player.
	 * @return the {@code MountType} of the player.
	 */
	public MountType getMountType()
	{
		return _mountType;
	}
	
	/**
	 * Stops all active effects on the actor.<br>
	 * This method calls the superclass implementation to clear effects.<br>
	 * It then updates and broadcasts the current status of the actor.
	 */
	@Override
	public void stopAllEffects()
	{
		super.stopAllEffects();
		updateAndBroadcastStatus();
	}
	
	/**
	 * Stops all active effects on the actor.<br>
	 * Effects that are designed to last through death will remain active.<br>
	 * This method is typically called when an actor dies or changes state.
	 */
	@Override
	public void stopAllEffectsExceptThoseThatLastThroughDeath()
	{
		super.stopAllEffectsExceptThoseThatLastThroughDeath();
		updateAndBroadcastStatus();
	}
	
	/**
	 * Stops all active effects that are not persistent during a subclass change.<br>
	 * This method updates the character status and broadcasts the changes to other players.
	 */
	public void stopAllEffectsNotStayOnSubclassChange()
	{
		getEffectList().stopEffects(info -> !info.getSkill().isStayOnSubclassChange(), true, true);
		updateAndBroadcastStatus();
	}
	
	/**
	 * Retrieves the {@code CubicList} of this player.
	 * @return the {@code CubicList} of this player.
	 */
	public CubicList getCubicList()
	{
		return _cubics;
	}
	
	/**
	 * Updates the information for abnormal effects.<br>
	 * This method broadcasts the current user information to all other players.
	 */
	@Override
	public void updateAbnormalEffect()
	{
		broadcastUserInfo();
	}
	
	/**
	 * Updates the inventory blocking status of the player.<br>
	 * If {@code true}, it schedules a task to re-enable the inventory after a delay.
	 * @param value The new blocking status to set.
	 */
	public void setInventoryBlockingStatus(boolean value)
	{
		_inventoryDisable = value;
		if (value)
		{
			ThreadPool.schedule(new InventoryEnableTask(this), 1500);
		}
	}
	
	/**
	 * Checks if the inventory system is currently disabled.
	 * @return {@code true} if the inventory is disabled, {@code false} otherwise.
	 */
	public boolean isInventoryDisabled()
	{
		return _inventoryDisable;
	}
	
	/**
	 * Retrieves the enchantment level of the currently active weapon.<br>
	 * It returns {@code 0} if no weapon is equipped.<br>
	 * The result is capped at a maximum value of {@code 127}.
	 * @return The enchantment level as an {@code int}.
	 */
	public int getEnchantEffect()
	{
		final Item wpn = getActiveWeaponInstance();
		return wpn == null ? 0 : Math.min(127, wpn.getEnchantLevel());
	}
	
	/**
	 * Sets the most recent {@code Npc} encountered as a folk NPC.<br>
	 * This updates the internal reference for tracking interactions.
	 * @param folkNpc The {@code Npc} object to store as the last folk NPC.
	 */
	public void setLastFolkNPC(Npc folkNpc)
	{
		_lastFolkNpc = folkNpc;
	}
	
	/**
	 * Retrieves the last {@code Npc} that was interacted with by this player.<br>
	 * This is useful for tracking recent interactions.
	 * @return the last {@code Npc} object or {@code null} if none exists.
	 */
	public Npc getLastFolkNPC()
	{
		return _lastFolkNpc;
	}
	
	/**
	 * Checks if the current player is participating in the festival.<br>
	 * This method queries the {@code SevenSignsFestival} instance.
	 * @return {@code true} if the player is a participant, {@code false} otherwise.
	 */
	public boolean isFestivalParticipant()
	{
		return SevenSignsFestival.getInstance().isParticipant(this);
	}
	
	/**
	 * Adds a specific item to the list of active soul shots.<br>
	 * This method registers an {@code itemId} for use in soul shot mechanics.
	 * @param itemId The unique identifier of the item to add.
	 */
	public void addAutoSoulShot(int itemId)
	{
		_activeSoulShots.add(itemId);
	}
	
	/**
	 * Removes a specific auto soul shot from the active list.<br>
	 * This method checks if the item exists in the current collection.
	 * @param itemId The unique identifier of the item to remove.
	 * @return {@code true} if the item was successfully removed, {@code false} otherwise.
	 */
	public boolean removeAutoSoulShot(int itemId)
	{
		return _activeSoulShots.remove(itemId);
	}
	
	/**
	 * Retrieves the set of active soul shots.
	 * @return a {@code Set<Integer>} containing the IDs of current soul shots.
	 */
	public Set<Integer> getAutoSoulShot()
	{
		return _activeSoulShots;
	}
	
	/**
	 * Refills the active soul shots for the player.<br>
	 * This method checks for valid items in the inventory and triggers their effects.<br>
	 * It handles both physical and magic types based on the provided flags.
	 * @param physical Set to {@code true} to process {@code SOULSHOT} items.
	 * @param magic Set to {@code true} to process {@code SPIRITSHOT} items.
	 */
	@Override
	public void rechargeShots(boolean physical, boolean magic)
	{
		Item item;
		IItemHandler handler;
		if ((_activeSoulShots == null) || _activeSoulShots.isEmpty())
		{
			return;
		}
		
		for (int itemId : _activeSoulShots)
		{
			item = _inventory.getItemByItemId(itemId);
			if (item != null)
			{
				final ActionType defaultAction = item.getTemplate().getDefaultAction();
				if (magic && (defaultAction == ActionType.SPIRITSHOT))
				{
					handler = ItemHandler.getInstance().getHandler(item.getEtcItem());
					if (handler != null)
					{
						handler.onItemUse(this, item, false);
					}
				}
				
				if (physical && (defaultAction == ActionType.SOULSHOT))
				{
					handler = ItemHandler.getInstance().getHandler(item.getEtcItem());
					if (handler != null)
					{
						handler.onItemUse(this, item, false);
					}
				}
			}
			else
			{
				removeAutoSoulShot(itemId);
			}
		}
	}
	
	/**
	 * Disables auto-shot for all active soul shots of a specific crystal level.<br>
	 * This method iterates through {@code _activeSoulShots}.<br>
	 * It checks if the item's crystal type matches the provided {@code crystalType}.<br>
	 * If it matches, the {@code disableAutoShot} method is called for that item.
	 * @param crystalType The level of the crystal type to filter by.
	 */
	public void disableAutoShotByCrystalType(int crystalType)
	{
		for (int itemId : _activeSoulShots)
		{
			if (ItemData.getInstance().getTemplate(itemId).getCrystalType().getLevel() == crystalType)
			{
				disableAutoShot(itemId);
			}
		}
	}
	
	/**
	 * Disables the automatic use of a specific item.<br>
	 * This method removes the item from the active soul shots list.<br>
	 * It also sends a notification packet to the player.
	 * @param itemId The unique identifier of the item to disable.
	 * @return {@code true} if the auto-shot was successfully disabled, {@code false} otherwise.
	 */
	public boolean disableAutoShot(int itemId)
	{
		if (_activeSoulShots.contains(itemId))
		{
			removeAutoSoulShot(itemId);
			sendPacket(new ExAutoSoulShot(itemId, 0));
			
			final SystemMessage sm = new SystemMessage(SystemMessageId.THE_AUTOMATIC_USE_OF_S1_HAS_BEEN_DEACTIVATED);
			sm.addItemName(itemId);
			sendPacket(sm);
			return true;
		}
		
		return false;
	}
	
	/**
	 * Disables all currently active automatic soul shots.<br>
	 * This method sends a packet to the client for each active item.<br>
	 * It also clears the internal list of active soul shots.
	 */
	public void disableAutoShotsAll()
	{
		for (int itemId : _activeSoulShots)
		{
			sendPacket(new ExAutoSoulShot(itemId, 0));
			final SystemMessage sm = new SystemMessage(SystemMessageId.THE_AUTOMATIC_USE_OF_S1_HAS_BEEN_DEACTIVATED);
			sm.addItemName(itemId);
			sendPacket(sm);
		}
		
		_activeSoulShots.clear();
	}
	
	/**
	 * Retrieves the current clan privileges for this character.
	 * @return the {@code ClanPrivileges} object containing all permissions.
	 */
	public ClanPrivileges getClanPrivileges()
	{
		return _clanPrivileges;
	}
	
	/**
	 * Updates the privileges for a specific clan.<br>
	 * This method clones the provided {@code ClanPrivileges} object to set the new values.
	 * @param clanPrivileges The new {@code ClanPrivileges} to apply.
	 */
	public void setClanPrivileges(ClanPrivileges clanPrivileges)
	{
		_clanPrivileges = clanPrivileges.clone();
	}
	
	/**
	 * Checks if the actor has the required permissions.<br>
	 * It compares the provided {@code ClanAccess} against the current privileges.
	 * @param access The {@code ClanAccess} level to check.
	 * @return {@code true} if the actor has sufficient access, {@code false} otherwise.
	 */
	public boolean hasAccess(ClanAccess access)
	{
		return _clanPrivileges.hasMinimumPrivileges(access);
	}
	
	// baron etc
	/**
	 * Sets the pledge class ID for the player.<br>
	 * This method also triggers a check for item restrictions based on the new class.
	 * @param id The unique identifier of the pledge class to set.
	 */
	public void setPledgeClass(int id)
	{
		_pledgeClass = id;
		checkItemRestriction();
	}
	
	/**
	 * Retrieves the current pledge class of the player.
	 * @return the {@code int} value representing the pledge class.
	 */
	public int getPledgeClass()
	{
		return _pledgeClass;
	}
	
	/**
	 * Sets the pledge type for the player.<br>
	 * This updates the internal {@code _pledgeType} field with the provided value.
	 * @param typeId The unique identifier for the pledge type.
	 */
	public void setPledgeType(int typeId)
	{
		_pledgeType = typeId;
	}
	
	/**
	 * Retrieves the current pledge type of the player.
	 * @return The integer value representing the {@code pledgeType}.
	 */
	@Override
	public int getPledgeType()
	{
		return _pledgeType;
	}
	
	/**
	 * Retrieves the current apprentice value.
	 * @return the {@code int} value of the apprentice.
	 */
	public int getApprentice()
	{
		return _apprentice;
	}
	
	/**
	 * Sets the unique identifier for the apprentice.<br>
	 * This updates the {@code _apprentice} field with the provided value.
	 * @param apprenticeId The unique ID of the apprentice to set.
	 */
	public void setApprentice(int apprenticeId)
	{
		_apprentice = apprenticeId;
	}
	
	/**
	 * Retrieves the sponsor ID of the actor.
	 * @return the {@code int} value representing the sponsor.
	 */
	public int getSponsor()
	{
		return _sponsor;
	}
	
	/**
	 * Sets the unique identifier for the player's sponsor.<br>
	 * This updates the {@code _sponsor} field with the provided value.
	 * @param sponsorId The unique ID of the sponsor to assign.
	 */
	public void setSponsor(int sponsorId)
	{
		_sponsor = sponsorId;
	}
	
	/**
	 * Sends a local system message to the player.<br>
	 * The {@code message} is localized before being sent.
	 * @param message The raw text content of the message to display.
	 */
	@Override
	public void sendMessage(String message)
	{
		sendPacket(new SystemMessage(SendMessageLocalisationData.getLocalisation(this, message)));
	}
	
	/**
	 * Sends a system message to the player.<br>
	 * This method handles localization based on the current configuration.
	 * @param message The text content to be displayed.
	 */
	public void sendSysMessage(String message)
	{
		if (GeneralConfig.GM_STARTUP_BUILDER_HIDE)
		{
			sendPacket(new CreatureSay(null, ChatType.GENERAL, "SYS", SendMessageLocalisationData.getLocalisation(this, message)));
		}
		else
		{
			sendMessage(message);
		}
	}
	
	/**
	 * Sets the visibility status of the player.<br>
	 * This method is only available to Game Masters.<br>
	 * It toggles silence, invulnerability, and invisibility based on the provided value.
	 * @param hide The desired visibility state.
	 * @return {@code true} if the status was successfully changed, or {@code false} otherwise.
	 */
	public boolean setHiding(boolean hide)
	{
		if (!isGM())
		{
			return false;
		}
		
		final boolean enteredWorld = hasEnteredWorld();
		if (enteredWorld)
		{
			if (isInvisible() && hide)
			{
				// Already hiding.
				return false;
			}
			
			if (!isInvisible() && !hide)
			{
				// Already visible.
				return false;
			}
		}
		
		setSilenceMode(hide);
		setInvul(hide);
		setInvisible(hide);
		
		final Summon summon = getSummon();
		if (summon != null)
		{
			summon.setInvisible(hide);
		}
		
		if (hide && enteredWorld)
		{
			World.forEachVisibleObject(this, Player.class, player ->
			{
				if (player.getTarget() == this)
				{
					player.setTarget(null);
				}
			});
		}
		
		broadcastUserInfo();
		return true;
	}
	
	/**
	 * Retrieves the {@code ObserverMode} of this player.
	 * @return the {@code ObserverMode} of this player.
	 */
	public ObserverMode getObserverMode()
	{
		return _observerMode;
	}
	
	/**
	 * Updates the last known location of the actor.<br>
	 * This method creates a new {@code Location} object using the current coordinates.
	 */
	public void setLastLocation()
	{
		_lastLoc.setXYZ(getX(), getY(), getZ());
	}
	
	/**
	 * Resets the last recorded location of the actor.<br>
	 * This method sets the coordinates of {@code _lastLoc} to {@code 0}, {@code 0}, and {@code 0}.
	 */
	public void unsetLastLocation()
	{
		_lastLoc.setXYZ(0, 0, 0);
	}
	
	/**
	 * Sets the side of the olympiad for this actor.<br>
	 * This updates the {@code _olympiadSide} field with the provided value.
	 * @param i The integer representing the olympiad side.
	 */
	public void setOlympiadSide(int i)
	{
		_olympiadSide = i;
	}
	
	/**
	 * Retrieves the side of the olympiad for the current actor.
	 * @return The integer value representing the olympiad side.
	 */
	public int getOlympiadSide()
	{
		return _olympiadSide;
	}
	
	/**
	 * Sets the unique identifier for the Olympiad game.<br>
	 * This value identifies which specific game instance the player is participating in.
	 * @param id The {@code int} ID of the Olympiad game.
	 */
	public void setOlympiadGameId(int id)
	{
		_olympiadGameId = id;
	}
	
	/**
	 * Retrieves the unique identifier for the current Olympiad game.
	 * @return The {@code int} ID of the Olympiad game.
	 */
	public int getOlympiadGameId()
	{
		return _olympiadGameId;
	}
	
	/**
	 * Retrieves the current number of Olympiad buffs. This value represents how many active buffs are currently applied.
	 * @return The total count of {@code olyBuffsCount}.
	 */
	public int getOlympiadBuffCount()
	{
		return _olyBuffsCount;
	}
	
	/**
	 * Sets the current number of Olympiad buffs for the player.<br>
	 * This updates the {@code _olyBuffsCount} field.
	 * @param buffs The new count of Olympiad buffs to set.
	 */
	public void setOlympiadBuffCount(int buffs)
	{
		_olyBuffsCount = buffs;
	}
	
	/**
	 * Retrieves the most recent location of the actor.<br>
	 * This method returns the {@code Location} stored in the internal cache.
	 * @return the last known {@code Location} object.
	 */
	public Location getLastLocation()
	{
		return _lastLoc;
	}
	
	/**
	 * Retrieves the current telemode status.<br>
	 * This value indicates whether teleportation is enabled for the player.
	 * @return The current telemode state as an {@code int}.
	 */
	public int getTeleMode()
	{
		return _telemode;
	}
	
	/**
	 * Sets the current telemode for the player.<br>
	 * This updates the {@code _telemode} field with a new value.
	 * @param mode The integer value representing the new telemode.
	 */
	public void setTeleMode(int mode)
	{
		_telemode = mode;
	}
	
	/**
	 * Updates the loto value at a specific index.<br>
	 * This method modifies the internal {@code _loto} array.
	 * @param i The index of the element to update.
	 * @param value The new value to assign to the specified index.
	 */
	public void setLoto(int i, int value)
	{
		_loto[i] = value;
	}
	
	/**
	 * Retrieves a specific value from the internal loto list.
	 * @param i The index of the element to retrieve.
	 * @return The integer value at the specified position.
	 */
	public int getLoto(int i)
	{
		return _loto[i];
	}
	
	/**
	 * Updates the race ticket count for a specific index.<br>
	 * This method modifies the internal {@code _raceTickets} collection.
	 * @param i The index of the race ticket to update.
	 * @param value The new value to assign to the ticket at the specified index.
	 */
	public void setRaceTicket(int i, int value)
	{
		_raceTickets[i] = value;
	}
	
	/**
	 * Retrieves the number of race tickets for a specific index.
	 * @param i The index of the ticket to retrieve.
	 * @return The integer value of the race ticket at the given index.
	 */
	public int getRaceTicket(int i)
	{
		return _raceTickets[i];
	}
	
	/**
	 * Checks if the message refusal status is active.
	 * @return {@code true} if the message was refused, {@code false} otherwise.
	 */
	public boolean getMessageRefusal()
	{
		return _messageRefusal;
	}
	
	/**
	 * Updates the message refusal status of the actor.<br>
	 * This method sets the {@code _messageRefusal} field to the provided value.<br>
	 * It also sends an {@code EtcStatusUpdate} packet to synchronize the state.
	 * @param mode The new boolean value for the message refusal status.
	 */
	public void setMessageRefusal(boolean mode)
	{
		_messageRefusal = mode;
		sendPacket(new EtcStatusUpdate(this));
	}
	
	/**
	 * Sets the current diet mode for the actor.<br>
	 * This method updates the {@code _dietMode} field.
	 * @param mode The boolean value to set for the diet mode.
	 */
	public void setDietMode(boolean mode)
	{
		_dietMode = mode;
	}
	
	/**
	 * Checks if the player is currently in diet mode.
	 * @return {@code true} if diet mode is active, {@code false} otherwise.
	 */
	public boolean getDietMode()
	{
		return _dietMode;
	}
	
	/**
	 * Sets whether the player currently refuses to trade.<br>
	 * Use {@code true} to enable refusal and {@code false} to disable it.
	 * @param mode The boolean value to set for trade refusal.
	 */
	public void setTradeRefusal(boolean mode)
	{
		_tradeRefusal = mode;
	}
	
	/**
	 * Checks if the player has refused a trade.
	 * @return {@code true} if the trade was refused, {@code false} otherwise.
	 */
	public boolean getTradeRefusal()
	{
		return _tradeRefusal;
	}
	
	/**
	 * Sets whether the player is currently refusing to trade.<br>
	 * This updates the {@code _exchangeRefusal} status.
	 * @param mode The boolean value to set for exchange refusal.
	 */
	public void setExchangeRefusal(boolean mode)
	{
		_exchangeRefusal = mode;
	}
	
	/**
	 * Checks if the player has refused an exchange.
	 * @return {@code true} if the exchange was refused, {@code false} otherwise.
	 */
	public boolean getExchangeRefusal()
	{
		return _exchangeRefusal;
	}
	
	/**
	 * Retrieves the current list of blocked entities.<br>
	 * This method returns the {@code BlockList} object associated with this actor.
	 * @return The {@code BlockList} containing all blocked entries.
	 */
	public BlockList getBlockList()
	{
		return _blockList;
	}
	
	/**
	 * Updates the hero status of the player.<br>
	 * This method manages the addition or removal of skills based on the {@code hero} value.<br>
	 * It also synchronizes the skill list with the client.
	 * @param hero The boolean flag indicating if the character is a hero.
	 */
	public void setHero(boolean hero)
	{
		if (hero && (_baseClass == _activeClass))
		{
			for (Skill skill : SkillTreeData.getInstance().getHeroSkillTree().values())
			{
				addSkill(skill, false); // Don't persist hero skills into database.
			}
		}
		else
		{
			for (Skill skill : SkillTreeData.getInstance().getHeroSkillTree().values())
			{
				removeSkill(skill, false, true); // Just remove skills from non-hero players.
			}
		}
		
		_hero = hero;
		setPledgeClass(ClanMember.calculatePledgeClass(this));
		sendSkillList();
	}
	
	/**
	 * Sets whether the player is currently in Olympiad mode.<br>
	 * This flag determines if specific Olympiad rules apply to the actor.
	 * @param value The boolean state to set for {@code _inOlympiadMode}.
	 */
	public void setInOlympiadMode(boolean value)
	{
		_inOlympiadMode = value;
	}
	
	/**
	 * Sets whether the olympiad has started.<br>
	 * This updates the {@code _olympiadStart} status.
	 * @param value The boolean state to set for the olympiad start.
	 */
	public void setOlympiadStart(boolean value)
	{
		_olympiadStart = value;
	}
	
	/**
	 * Checks if the Olympiad event has currently started.
	 * @return {@code true} if the Olympiad is active, {@code false} otherwise.
	 */
	public boolean isOlympiadStart()
	{
		return _olympiadStart;
	}
	
	/**
	 * Checks if the current actor is a hero.
	 * @return {@code true} if the actor is a hero, {@code false} otherwise.
	 */
	public boolean isHero()
	{
		return _hero;
	}
	
	/**
	 * Checks if the player is currently in Olympiad mode.
	 * @return {@code true} if the player is in Olympiad mode, {@code false} otherwise.
	 */
	public boolean isInOlympiadMode()
	{
		return _inOlympiadMode;
	}
	
	/**
	 * Checks if the player cannot use escape skills, escape items or /unstuck.<br>
	 * Escaping is not possible during a duel.
	 * @return {@code true} if the player cannot escape, {@code false} otherwise.
	 */
	@Override
	public boolean cannotEscape()
	{
		return super.cannotEscape() || _isInDuel;
	}
	
	/**
	 * Checks if the player is currently in a duel.
	 * @return {@code true} if the player is in a duel, {@code false} otherwise.
	 */
	@Override
	public boolean isInDuel()
	{
		return _isInDuel;
	}
	
	/**
	 * Sets the {@code _startingDuel} flag to {@code true}.<br>
	 * This method initializes the state for a starting duel.
	 */
	public void setStartingDuel()
	{
		_startingDuel = true;
	}
	
	/**
	 * Checks whether this player is in the process of starting a duel.
	 * @return {@code true} if a duel is starting, {@code false} otherwise.
	 */
	public boolean isStartingDuel()
	{
		return _startingDuel;
	}
	
	/**
	 * Retrieves the unique identifier for the current duel.
	 * @return the {@code int} value of the duel ID.
	 */
	@Override
	public int getDuelId()
	{
		return _duelId;
	}
	
	/**
	 * Updates the current duel state of the player.<br>
	 * This method sets the internal {@code _duelState} variable to a new value.
	 * @param mode The integer representing the new duel mode.
	 */
	public void setDuelState(int mode)
	{
		_duelState = mode;
	}
	
	/**
	 * Retrieves the current state of the duel.
	 * @return The integer value representing the current {@code duelState}.
	 */
	public int getDuelState()
	{
		return _duelState;
	}
	
	/**
	 * Sets the duel status for the player.<br>
	 * If {@code duelId} is greater than {@code 0}, the player enters a duel state.<br>
	 * If {@code duelId} is {@code 0} or less, the player exits the duel and resumes normal behavior.
	 * @param duelId The unique identifier for the duel.
	 */
	public void setInDuel(int duelId)
	{
		if (duelId > 0)
		{
			_isInDuel = true;
			_duelState = Duel.DUELSTATE_DUELLING;
			_duelId = duelId;
		}
		else
		{
			if (_duelState == Duel.DUELSTATE_DEAD)
			{
				enableAllSkills();
				getStatus().startHpMpRegeneration();
			}
			
			_isInDuel = false;
			_duelState = Duel.DUELSTATE_NODUEL;
			_duelId = 0;
		}
		
		_startingDuel = false;
	}
	
	/**
	 * Retrieves the message sent when a duel cannot be initiated.<br>
	 * This method creates a new {@code SystemMessage} containing the reason for the failure.<br>
	 * It also updates the internal state to the default no-opponent message.
	 * @return A {@code SystemMessage} object containing the duel rejection text.
	 */
	public SystemMessage getNoDuelReason()
	{
		final SystemMessage sm = new SystemMessage(_noDuelReason);
		sm.addPcName(this);
		_noDuelReason = SystemMessageId.THERE_IS_NO_OPPONENT_TO_RECEIVE_YOUR_CHALLENGE_FOR_A_DUEL;
		return sm;
	}
	
	/**
	 * Checks if the character is eligible to start a duel.<br>
	 * This method verifies various conditions such as health, combat status, and location.<br>
	 * It updates {@code _noDuelReason} if the check fails.
	 * @return {@code true} if the character can duel, {@code false} otherwise.
	 */
	public boolean canDuel()
	{
		if (isInCombat() || isJailed())
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_CURRENTLY_ENGAGED_IN_BATTLE;
			return false;
		}
		
		if (isDead() || isAlikeDead() || ((getCurrentHp() < (getMaxHp() / 2)) || (getCurrentMp() < (getMaxMp() / 2))))
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_S_HP_OR_MP_IS_BELOW_50;
			return false;
		}
		
		if (_isInDuel || _startingDuel)
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_ALREADY_ENGAGED_IN_A_DUEL;
			return false;
		}
		
		if (_inOlympiadMode)
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_PARTICIPATING_IN_THE_OLYMPIAD;
			return false;
		}
		
		if (isCursedWeaponEquipped() || (getKarma() > 0))
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_IN_A_CHAOTIC_STATE;
			return false;
		}
		
		if (getSiegeState() != 0)
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_PARTICIPATING_IN_A_SIEGE_WAR;
			return false;
		}
		
		if (_privateStoreType != PrivateStoreType.NONE)
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_CURRENTLY_ENGAGED_IN_A_PRIVATE_STORE_OR_MANUFACTURE;
			return false;
		}
		
		if (isMounted() || isInBoat())
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_CURRENTLY_RIDING_A_BOAT_STEED_OR_STRIDER;
			return false;
		}
		
		if (_fishing)
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_CURRENTLY_FISHING;
			return false;
		}
		
		if (isInsideZone(ZoneId.PVP) || isInsideZone(ZoneId.PEACE) || isInsideZone(ZoneId.SIEGE) || isInsideZone(ZoneId.NO_PVP) || isInsideZone(ZoneId.NO_RESTART))
		{
			_noDuelReason = SystemMessageId.C1_CANNOT_MAKE_A_CHALLENGE_TO_A_DUEL_BECAUSE_C1_IS_CURRENTLY_IN_A_DUEL_PROHIBITED_AREA_PEACEFUL_ZONE_SEVEN_SIGNS_ZONE_NEAR_WATER_RESTART_PROHIBITED_AREA;
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks if the player has a noble status.
	 * @return {@code true} if the player is noble, {@code false} otherwise.
	 */
	public boolean isNoble()
	{
		return _noble;
	}
	
	/**
	 * Updates the noble status of the player.<br>
	 * If {@code true}, it adds all skills from the noble skill tree.<br>
	 * If {@code false}, it removes those skills and updates the internal state.
	 * @param value The new noble status to set.
	 */
	public void setNoble(boolean value)
	{
		final Collection<Skill> nobleSkillTree = SkillTreeData.getInstance().getNobleSkillTree().values();
		if (value)
		{
			for (Skill skill : nobleSkillTree)
			{
				addSkill(skill, false);
			}
		}
		else
		{
			for (Skill skill : nobleSkillTree)
			{
				removeSkill(skill, false, true);
			}
		}
		
		_noble = value;
		setPledgeClass(ClanMember.calculatePledgeClass(this));
		sendSkillList();
	}
	
	/**
	 * Sets the level at which the character joined the academy.<br>
	 * This value is stored in the {@code _lvlJoinedAcademy} field.
	 * @param lvl The level to set for joining the academy.
	 */
	public void setLvlJoinedAcademy(int lvl)
	{
		_lvlJoinedAcademy = lvl;
	}
	
	/**
	 * Retrieves the level at which the character joined the academy.
	 * @return the academy join level as an {@code int}.
	 */
	public int getLvlJoinedAcademy()
	{
		return _lvlJoinedAcademy;
	}
	
	/**
	 * Checks if the player is a member of an academy.<br>
	 * It returns {@code true} if the level joined in the academy is greater than {@code 0}.
	 * @return {@code true} if the player is an academy member, {@code false} otherwise.
	 */
	@Override
	public boolean isAcademyMember()
	{
		return _lvlJoinedAcademy > 0;
	}
	
	/**
	 * Sets the team for this actor.<br>
	 * This method updates the team and broadcasts the new status to all related entities.
	 * @param team The {@code Team} object to assign.
	 */
	@Override
	public void setTeam(Team team)
	{
		super.setTeam(team);
		broadcastUserInfo();
		if (hasSummon())
		{
			_summon.broadcastStatusUpdate();
		}
	}
	
	/**
	 * Updates the peace preference for the player.<br>
	 * This value determines if the character seeks peaceful interactions.
	 * @param wantsPeace The new peace status to set.
	 */
	public void setWantsPeace(int wantsPeace)
	{
		_wantsPeace = wantsPeace;
	}
	
	/**
	 * Checks if the player has requested a state of peace.<br>
	 * This value determines how the character interacts with others.
	 * @return the current peace status as an {@code int}.
	 */
	public int getWantsPeace()
	{
		return _wantsPeace;
	}
	
	/**
	 * Checks if the actor is currently engaged in fishing.
	 * @return {@code true} if the actor is fishing, {@code false} otherwise.
	 */
	public boolean isFishing()
	{
		return _fishing;
	}
	
	/**
	 * Updates the current fishing status of the player.<br>
	 * Sets the {@code _fishing} field to the provided value.
	 * @param fishing The new fishing state to set. Use {@code true} for active or {@code false} for inactive.
	 */
	public void setFishing(boolean fishing)
	{
		_fishing = fishing;
	}
	
	/**
	 * Sends the list of skills to the client.<br>
	 * This method schedules a task to run after {@code 300} milliseconds.<br>
	 * It gathers all skills and sends them as a {@code SkillList} packet.
	 */
	public synchronized void sendSkillList()
	{
		if (_skillListTask == null)
		{
			_skillListTask = ThreadPool.schedule(() ->
			{
				boolean isDisabled = false;
				final Transform transform = getTransformation();
				final SkillList skillList = new SkillList();
				for (Skill skill : getAllSkills())
				{
					if ((skill == null) || ((transform != null) && !skill.isPassive()) || (hasTransformSkill(skill.getId()) && skill.isPassive()))
					{
						continue;
					}
					
					if (_clan != null)
					{
						isDisabled = skill.isClanSkill() && (_clan.getReputationScore() <= 0);
					}
					
					final EnchantSkillLearn esl = EnchantSkillGroupsData.getInstance().getSkillEnchantmentBySkillId(skill.getId());
					final boolean isEnchantable = (esl != null) && (skill.getLevel() >= esl.getBaseLevel());
					
					final int subLevel = skill.getSubLevel();
					skillList.addSkill(skill.getDisplayId(), subLevel > 0 ? subLevel : skill.getDisplayLevel(), skill.isPassive(), isDisabled, isEnchantable);
				}
				
				if (transform != null)
				{
					final Map<Integer, Integer> ts = new TreeMap<>();
					for (SkillHolder holder : transform.getTemplate(this).getSkills())
					{
						final int holderSkillId = holder.getSkillId();
						ts.putIfAbsent(holderSkillId, holder.getSkillLevel());
						if (ts.get(holderSkillId) < holder.getSkillLevel())
						{
							ts.put(holderSkillId, holder.getSkillLevel());
						}
					}
					
					for (AdditionalSkillHolder holder : transform.getTemplate(this).getAdditionalSkills())
					{
						if (getLevel() >= holder.getMinLevel())
						{
							final int holderSkillId = holder.getSkillId();
							ts.putIfAbsent(holderSkillId, holder.getSkillLevel());
							if (ts.get(holderSkillId) < holder.getSkillLevel())
							{
								ts.put(holderSkillId, holder.getSkillLevel());
							}
						}
					}
					
					// Add collection skills.
					if (transform.isFlying())
					{
						for (SkillLearn skill : SkillTreeData.getInstance().getCollectSkillTree().values())
						{
							final int skillId = skill.getSkillId();
							if ((getKnownSkill(skillId) != null) && (!ts.containsKey(skillId) || (ts.get(skillId) < skill.getSkillLevel())))
							{
								ts.put(skillId, skill.getSkillLevel());
							}
						}
					}
					
					for (Entry<Integer, Integer> transformSkill : ts.entrySet())
					{
						final Skill sk = SkillData.getInstance().getSkill(transformSkill.getKey(), transformSkill.getValue());
						addTransformSkill(sk);
						skillList.addSkill(transformSkill.getKey(), transformSkill.getValue(), false, false, false);
					}
				}
				
				sendPacket(skillList);
				_skillListTask = null;
			}, 300);
		}
	}
	
	/**
	 * Adds a new sub-class to the player character.<br>
	 * This method checks if the player has reached the maximum limit before adding.<br>
	 * It saves the new class data to the database and initializes the skill tree.
	 * @param classId The unique identifier for the new class.
	 * @param classIndex The index position of the sub-class.
	 * @return {@code true} if the sub-class was added successfully, otherwise {@code false}.
	 */
	public boolean addSubClass(int classId, int classIndex)
	{
		if (_subclassLock)
		{
			return false;
		}
		
		_subclassLock = true;
		
		try
		{
			if ((getTotalSubClasses() == PlayerConfig.MAX_SUBCLASS) || (classIndex == 0))
			{
				return false;
			}
			
			final Map<Integer, SubClassHolder> subclasses = getSubClasses();
			if (subclasses.containsKey(classIndex))
			{
				return false;
			}
			
			// Note: Never change _classIndex in any method other than setActiveClass().
			
			final SubClassHolder newClass = new SubClassHolder();
			newClass.setPlayerClass(classId);
			newClass.setClassIndex(classIndex);
			
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement(ADD_CHAR_SUBCLASS))
			{
				// Store the basic info about this new sub-class.
				ps.setInt(1, getObjectId());
				ps.setInt(2, newClass.getId());
				ps.setLong(3, newClass.getExp());
				ps.setLong(4, newClass.getSp());
				ps.setInt(5, newClass.getLevel());
				ps.setInt(6, newClass.getClassIndex()); // <-- Added
				ps.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "WARNING: Could not add character sub class for " + getName() + ": " + e.getMessage(), e);
				return false;
			}
			
			// Commit after database INSERT incase exception is thrown.
			subclasses.put(newClass.getClassIndex(), newClass);
			
			final PlayerClass subTemplate = PlayerClass.getPlayerClass(classId);
			final Map<Integer, SkillLearn> skillTree = SkillTreeData.getInstance().getCompleteClassSkillTree(subTemplate);
			final Map<Integer, Skill> prevSkillList = new HashMap<>();
			for (SkillLearn skillInfo : skillTree.values())
			{
				if (skillInfo.getGetLevel() <= 40)
				{
					final int skillInfoId = skillInfo.getSkillId();
					final Skill prevSkill = prevSkillList.get(skillInfoId);
					final Skill newSkill = SkillData.getInstance().getSkill(skillInfoId, skillInfo.getSkillLevel());
					if ((prevSkill != null) && (prevSkill.getLevel() > newSkill.getLevel()))
					{
						continue;
					}
					
					prevSkillList.put(newSkill.getId(), newSkill);
					storeSkill(newSkill, prevSkill, classIndex);
				}
			}
			
			return true;
		}
		finally
		{
			_subclassLock = false;
		}
	}
	
	/**
	 * Updates a specific sub-class for the player.<br>
	 * This method removes existing data for the old sub-class and adds the new one.<br>
	 * It handles database cleanup for shortcuts, skills, and effects.
	 * @param classIndex The index of the sub-class to be modified.
	 * @param newClassId The ID of the new sub-class to assign.
	 * @return {@code true} if the modification was successful, {@code false} otherwise.
	 */
	public boolean modifySubClass(int classIndex, int newClassId)
	{
		final SubClassHolder subClass = getSubClasses().get(classIndex);
		if (subClass == null)
		{
			return false;
		}
		
		// Notify to scripts before class is removed.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_PROFESSION_CANCEL, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerProfessionCancel(this, subClass.getId()), this);
		}
		
		getSubClasses().remove(classIndex);
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement deleteHennas = con.prepareStatement(DELETE_CHAR_HENNA);
			PreparedStatement deleteShortcuts = con.prepareStatement(DELETE_CHAR_SHORTCUTS);
			PreparedStatement deleteSkillReuse = con.prepareStatement(DELETE_SKILL_SAVE);
			PreparedStatement deleteSkills = con.prepareStatement(DELETE_CHAR_SKILLS);
			PreparedStatement deleteSubclass = con.prepareStatement(DELETE_CHAR_SUBCLASS))
		{
			final int objectId = getObjectId();
			
			// Remove class permitted hennas.
			for (int slot = 1; slot < 4; slot++)
			{
				final Henna henna = _hennas.get(slot);
				if (henna != null)
				{
					deleteHennas.setInt(1, objectId);
					deleteHennas.setInt(2, slot);
					deleteHennas.setInt(3, classIndex);
					deleteHennas.execute();
				}
			}
			
			// Remove all shortcuts info stored for this sub-class.
			deleteShortcuts.setInt(1, objectId);
			deleteShortcuts.setInt(2, classIndex);
			deleteShortcuts.execute();
			
			// Remove all effects info stored for this sub-class.
			deleteSkillReuse.setInt(1, objectId);
			deleteSkillReuse.setInt(2, classIndex);
			deleteSkillReuse.execute();
			
			// Remove all skill info stored for this sub-class.
			deleteSkills.setInt(1, objectId);
			deleteSkills.setInt(2, classIndex);
			deleteSkills.execute();
			
			// Remove all basic info stored about this sub-class.
			deleteSubclass.setInt(1, objectId);
			deleteSubclass.setInt(2, classIndex);
			deleteSubclass.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not modify sub class for " + getName() + " to class index " + classIndex + ": " + e.getMessage(), e);
			return false;
		}
		
		return addSubClass(newClassId, classIndex);
	}
	
	/**
	 * Checks if the current actor belongs to a subclass.<br>
	 * It returns {@code true} if the {@code _classIndex} is greater than {@code 0}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the actor is a subclass, {@code false} otherwise.
	 */
	public boolean isSubClassActive()
	{
		return _classIndex > 0;
	}
	
	/**
	 * Retrieves the map of all registered sub-classes.<br>
	 * The keys are unique identifiers for each sub-class.
	 * @return a {@code Map<Integer, SubClassHolder>} containing the sub-classes.
	 */
	public Map<Integer, SubClassHolder> getSubClasses()
	{
		return _subClasses;
	}
	
	/**
	 * Calculates the total number of subclasses available.<br>
	 * This method retrieves all subclasses and returns their count.
	 * @return The total number of subclasses as an {@code int}.
	 */
	public int getTotalSubClasses()
	{
		return getSubClasses().size();
	}
	
	/**
	 * Retrieves the base class ID of the actor.<br>
	 * This value identifies the primary template used for this entity.
	 * @return The integer ID of the base class.
	 */
	public int getBaseClass()
	{
		return _baseClass;
	}
	
	/**
	 * Retrieves the ID of the currently active class.
	 * @return the {@code int} value representing the active class.
	 */
	public int getActiveClass()
	{
		return _activeClass;
	}
	
	/**
	 * Retrieves the unique index of the class. <br>
	 * This value identifies the specific class type in the system.
	 * @return The integer index of the class.
	 */
	public int getClassIndex()
	{
		return _classIndex;
	}
	
	/**
	 * Sets the active class for the player based on the provided ID.<br>
	 * This method retrieves the corresponding {@code PlayerTemplate}.<br>
	 * It also notifies any listeners of a profession change.
	 * @param classId The unique identifier for the character class.
	 */
	private void setClassTemplate(int classId)
	{
		_activeClass = classId;
		
		final PlayerTemplate pcTemplate = PlayerTemplateData.getInstance().getTemplate(classId);
		if (pcTemplate == null)
		{
			LOGGER.severe("Missing template for classId: " + classId);
			throw new Error();
		}
		
		// Set the template of the Player.
		setTemplate(pcTemplate);
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_PROFESSION_CHANGE, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerProfessionChange(this, pcTemplate, isSubClassActive()), this);
		}
	}
	
	/**
	 * Tells whether a skill belongs to the character rather than to its current class.
	 * @param skillId The skill to check.
	 * @return {@code true} for hero and noblesse skills.
	 */
	private static boolean isCharacterWideSkill(int skillId)
	{
		final SkillTreeData skillTrees = SkillTreeData.getInstance();
		for (Skill skill : skillTrees.getHeroSkillTree().values())
		{
			if ((skill != null) && (skill.getId() == skillId))
			{
				return true;
			}
		}
		
		for (Skill skill : skillTrees.getNobleSkillTree().values())
		{
			if ((skill != null) && (skill.getId() == skillId))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Changes the character to a new subclass based on the provided index.<br>
	 * This method handles all necessary resets including skills, effects, and stats.<br>
	 * It prevents switching if the character is currently transformed.
	 * @param classIndex The index of the subclass to switch to.
	 */
	public void setActiveClass(int classIndex)
	{
		if (_subclassLock)
		{
			return;
		}
		
		_subclassLock = true;
		
		try
		{
			// Cannot switch or change subclasses while transformed.
			if (getTransformation() != null)
			{
				return;
			}
			
			// Remove active item skills before saving char to database.
			// Because worn items may differ the next time this class is chosen.
			for (Item item : _inventory.getAugmentedItems())
			{
				if ((item != null) && item.isEquipped())
				{
					item.getAugmentation().removeBonus(this);
				}
			}
			
			// Abort any kind of cast.
			abortCast();
			
			if (isChannelized())
			{
				getSkillChannelized().abortChannelization();
			}
			
			// 1. Call store() before modifying _classIndex to avoid skill effects rollover.
			// 2. Register the correct _classId against applied 'classIndex'.
			store(PlayerConfig.SUBCLASS_STORE_SKILL_COOLTIME);
			
			// Hero and noblesse skills belong to the character, not to the class, so their reuse survives the switch.
			final Map<Long, TimeStamp> keptReuse = new HashMap<>();
			for (Entry<Long, TimeStamp> entry : getSkillReuseTimeStamps().entrySet())
			{
				if (isCharacterWideSkill(entry.getValue().getSkillId()))
				{
					keptReuse.put(entry.getKey(), entry.getValue());
				}
			}
			
			resetTimeStamps();
			getSkillReuseTimeStamps().putAll(keptReuse);
			
			// Clear charges.
			_charges.set(0);
			stopChargeTask();
			
			if (hasServitor())
			{
				_summon.unSummon(this);
			}
			
			if (classIndex == 0)
			{
				setClassTemplate(_baseClass);
			}
			else
			{
				try
				{
					setClassTemplate(getSubClasses().get(classIndex).getId());
				}
				catch (Exception e)
				{
					LOGGER.log(Level.WARNING, "Could not switch " + getName() + "'s sub class to class index " + classIndex + ": " + e.getMessage(), e);
					return;
				}
			}
			
			_classIndex = classIndex;
			setLearningClass(getPlayerClass());
			
			if (isInParty())
			{
				_party.recalculatePartyLevel();
			}
			
			// Update the character's change in class status.
			// 1. Remove any active cubics from the player.
			// 2. Renovate the characters table in the database with the new class info, storing also buff/effect data.
			// 3. Remove all existing skills.
			// 4. Restore all the learned skills for the current class from the database.
			// 5. Restore effect/buff data for the new class.
			// 6. Restore henna data for the class, applying the new stat modifiers while removing existing ones.
			// 7. Reset HP/MP/CP stats and send Server->Client character status packet to reflect changes.
			// 8. Restore shortcut data related to this class.
			// 9. Resend a class change animation effect to broadcast to all nearby players.
			_autoUseSettings.getAutoSkills().clear();
			_autoUseSettings.getAutoBuffs().clear();
			for (Skill oldSkill : getAllSkills())
			{
				removeSkill(oldSkill, false, true);
			}
			
			stopAllEffectsExceptThoseThatLastThroughDeath();
			stopAllEffectsNotStayOnSubclassChange();
			getEffectList().stopAllToggles();
			_cubics.stopAll();
			_recipeBook.restore(false);
			
			// Restore any Death Penalty Buff.
			_deathPenalty.restore();
			
			restoreSkills();
			rewardSkills();
			regiveTemporarySkills();
			getInventory().applyItemSkills();
			
			// Prevents some issues when changing between subclases that shares skills.
			resetDisabledSkills();
			
			restoreEffects();
			
			sendPacket(new EtcStatusUpdate(this));
			
			// if player has quest 422: Repent Your Sins, remove it
			final QuestState st = getQuestState("Q00422_RepentYourSins");
			if (st != null)
			{
				st.exitQuest(true);
			}
			
			_hennas.restore();
			sendPacket(new HennaInfo(this));
			
			final int maxHp = getMaxHp();
			if (getCurrentHp() > maxHp)
			{
				setCurrentHp(maxHp);
			}
			
			final int maxMp = getMaxMp();
			if (getCurrentMp() > maxMp)
			{
				setCurrentMp(maxMp);
			}
			
			final int maxCp = getMaxCp();
			if (getCurrentCp() > maxCp)
			{
				setCurrentCp(maxCp);
			}
			
			refreshOverloaded();
			refreshExpertisePenalty();
			broadcastUserInfo();
			
			// Clear resurrect xp calculation.
			setExpBeforeDeath(0);
			
			_shortcuts.restoreMe();
			sendPacket(new ShortcutInit(this));
			broadcastPacket(new SocialAction(getObjectId(), SocialAction.LEVEL_UP));
			sendPacket(new SkillCoolTime(this));
			sendPacket(new ExStorageMaxCount(this));
		}
		finally
		{
			_subclassLock = false;
		}
	}
	
	/**
	 * Stops the task that warns users to take a break.<br>
	 * This method cancels the active {@code _taskWarnUserTakeBreak} if it exists.<br>
	 * It then sets the task reference to {@code null}.
	 */
	public void stopWarnUserTakeBreak()
	{
		if (_taskWarnUserTakeBreak == null)
		{
			return;
		}
		
		_taskWarnUserTakeBreak.cancel(true);
		_taskWarnUserTakeBreak = null;
	}
	
	/**
	 * Starts a recurring task to remind users to take a break.<br>
	 * This method schedules the {@code WarnUserTakeBreakTask} every 1 hour.<br>
	 * It ensures that only one instance of the task is running at a time.
	 */
	public void startWarnUserTakeBreak()
	{
		if (_taskWarnUserTakeBreak == null)
		{
			_taskWarnUserTakeBreak = ThreadPool.scheduleAtFixedRate(new WarnUserTakeBreakTask(this), 7200000, 7200000);
		}
	}
	
	/**
	 * Stops the active pet rental task.<br>
	 * This method handles the logic for when a rented pet expires.<br>
	 * It teleports the player to a town if they are in a flying zone and then cancels the {@code _taskRentPet} task.
	 */
	public void stopRentPet()
	{
		if (_taskRentPet != null)
		{
			// If the rent of a wyvern expires while over a flying zone, tp to down before unmounting.
			if (checkLandingState() && (_mountType == MountType.WYVERN))
			{
				teleToLocation(TeleportWhereType.TOWN);
			}
			
			if (dismount()) // This should always be true now, since we teleported already.
			{
				_taskRentPet.cancel(true);
				_taskRentPet = null;
			}
		}
	}
	
	/**
	 * Starts a recurring task to handle pet rentals.<br>
	 * This method schedules the {@code RentPetTask} using the {@code ThreadPool}.<br>
	 * The task repeats every {@code seconds} amount of time.
	 * @param seconds The interval in seconds between each task execution.
	 */
	public void startRentPet(int seconds)
	{
		if (_taskRentPet == null)
		{
			_taskRentPet = ThreadPool.scheduleAtFixedRate(new RentPetTask(this), seconds * 1000, seconds * 1000);
		}
	}
	
	/**
	 * Checks if the pet is currently being rented.<br>
	 * Returns {@code true} if a rental task exists.<br>
	 * Returns {@code false} otherwise.
	 * @return {@code true} if the pet is rented, {@code false} otherwise.
	 */
	public boolean isRentedPet()
	{
		return _taskRentPet != null;
	}
	
	/**
	 * Stops the active water task for this player.<br>
	 * This method cancels the {@code _taskWater} scheduled task if it exists.<br>
	 * It also clears the reference and sends a {@code SetupGauge} packet to update the UI.
	 */
	public void stopWaterTask()
	{
		if (_taskWater == null)
		{
			return;
		}
		
		_taskWater.cancel(false);
		_taskWater = null;
		sendPacket(new SetupGauge(getObjectId(), 2, 0));
	}
	
	/**
	 * Starts the underwater breathing task for the player.<br>
	 * This method calculates the maximum time a player can stay underwater based on their {@code BREATH} stat.<br>
	 * It then sends a {@code SetupGauge} packet and schedules a repeating {@code WaterTask}.
	 */
	public void startWaterTask()
	{
		if (isDead() || (_taskWater != null))
		{
			return;
		}
		
		// Base time in water is 60 seconds (60000 milliseconds).
		final int baseTimeInWater = 60000;
		
		// Calculate the total stat as a percentage of the base time.
		final double breathPercentage = calcStat(Stat.BREATH, getBaseTemplate().getBaseBreath()) / 100d;
		
		// Apply the percentage to the base time.
		final int timeInWater = (int) (baseTimeInWater * breathPercentage);
		
		// Send the setup gauge packet with the calculated time.
		sendPacket(new SetupGauge(getObjectId(), 2, timeInWater));
		
		// Schedule the water task.
		_taskWater = ThreadPool.scheduleAtFixedRate(new WaterTask(this), timeInWater, 1000);
	}
	
	/**
	 * Checks if the actor is currently in water.<br>
	 * This method returns {@code true} if a water task exists.<br>
	 * It returns {@code false} if no water task is present.
	 * @return {@code true} if the actor is in water, {@code false} otherwise.
	 */
	public boolean isInWater()
	{
		return _taskWater != null;
	}
	
	/**
	 * Checks if the player is currently in a water zone.<br>
	 * Starts the water task if the player is in {@code ZoneId.WATER}.<br>
	 * Stops the water task if the player is not in a water zone.
	 */
	public void checkWaterState()
	{
		if (isInsideZone(ZoneId.WATER))
		{
			startWaterTask();
		}
		else
		{
			stopWaterTask();
		}
	}
	
	/**
	 * Handles the logic when a player enters the game world.<br>
	 * This method initializes various states such as skills, buffs, and zone positions.<br>
	 * It also notifies friends and triggers relevant events for scripts and mentors.
	 */
	public void onPlayerEnter()
	{
		startWarnUserTakeBreak();
		
		if (SevenSigns.getInstance().isSealValidationPeriod() || SevenSigns.getInstance().isCompResultsPeriod())
		{
			if (!isGM() && isIn7sDungeon() && (SevenSigns.getInstance().getPlayerCabal(getObjectId()) != SevenSigns.getInstance().getCabalHighestScore()))
			{
				teleToLocation(TeleportWhereType.TOWN);
				setIn7sDungeon(false);
				sendMessage("You have been teleported to the nearest town due to the beginning of the Seal Validation period.");
			}
		}
		else
		{
			if (!isGM() && isIn7sDungeon() && (SevenSigns.getInstance().getPlayerCabal(getObjectId()) == SevenSigns.CABAL_NULL))
			{
				teleToLocation(TeleportWhereType.TOWN);
				setIn7sDungeon(false);
				sendMessage("You have been teleported to the nearest town because you have not signed for any cabal.");
			}
		}
		
		if (isGM() && !GeneralConfig.GM_STARTUP_BUILDER_HIDE)
		{
			// Bleah, see L2J custom below.
			if (isInvul())
			{
				sendMessage("Entering world in Invulnerable mode.");
			}
			
			if (isInvisible())
			{
				sendMessage("Entering world in Invisible mode.");
			}
			
			if (_silenceMode)
			{
				sendMessage("Entering world in Silence mode.");
			}
		}
		
		// Buff and status icons
		if (PlayerConfig.STORE_SKILL_COOLTIME)
		{
			restoreEffects();
		}
		
		revalidateZone(true);
		
		_friends.notifyStatus();
		if (!isGM() && PlayerConfig.DECREASE_SKILL_LEVEL)
		{
			checkPlayerSkills();
		}
		
		try
		{
			for (ZoneType zone : ZoneManager.getInstance().getZones(this))
			{
				zone.onPlayerLoginInside(this);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "", e);
		}
		
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_LOGIN, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerLogin(this), this);
		}
		
		// TODO : Need to fix that hack!
		if (!isDead())
		{
			// Run on a separate thread to give time to above events to be notified.
			ThreadPool.schedule(() ->
			{
				setCurrentHp(_originalHp);
				setCurrentMp(_originalMp);
				setCurrentCp(_originalCp);
			}, 300);
		}
	}
	
	/**
	 * Restores the player's current health, mana, and chaos points.<br>
	 * This method sets these values to their maximum amounts immediately.
	 */
	@Override
	public void fullRestore()
	{
		setCurrentHp(getMaxHp());
		setCurrentMp(getMaxMp());
		setCurrentCp(getMaxCp());
	}
	
	/**
	 * Retrieves the timestamp of the last access.<br>
	 * This value represents when the actor was last active.
	 * @return The {@code long} value of the last access time.
	 */
	public long getLastAccess()
	{
		return _lastAccess;
	}
	
	/**
	 * Updates the timestamp of the last access.<br>
	 * This method sets the internal {@code _lastAccess} field.
	 * @param lastAccess The new timestamp to set for the last access.
	 */
	protected void setLastAccess(long lastAccess)
	{
		_lastAccess = lastAccess;
	}
	
	/**
	 * Resurrects the actor and resets its status.<br>
	 * This method cancels decay tasks and updates the player's state.<br>
	 * It also teleports summons to the player if they are in a peace zone.<br>
	 * Finally, it notifies the current instance of the revival.
	 */
	@Override
	public void doRevive()
	{
		super.doRevive();
		
		// Stop decay task.
		DecayTaskManager.getInstance().cancel(this);
		
		updateEffectIcons();
		sendPacket(new EtcStatusUpdate(this));
		_revivePet = false;
		_reviveRequested = 0;
		_revivePower = 0;
		
		// Teleport summon to player.
		if (isInsideZone(ZoneId.PEACE) && (_summon != null) && !_summon.isInsideZone(ZoneId.SIEGE))
		{
			_summon.teleToLocation(getLocation(), true);
		}
		
		if (isMounted())
		{
			startFeed(_mountNpcId);
		}
		
		if (isInParty() && _party.isInDimensionalRift() && !DimensionalRiftManager.getInstance().checkIfInPeaceZone(getX(), getY(), getZ()))
		{
			_party.getDimensionalRift().memberRessurected(this);
		}
		
		// Notify instance
		final Instance instance = getInstanceWorld();
		if (instance != null)
		{
			instance.doRevive(this);
		}
	}
	
	/**
	 * Sets the name for this {@code Player}.<br>
	 * This method updates the name and registers it with the {@code PlayerInfoTable}.
	 * @param value The new name to assign.
	 */
	@Override
	public void setName(String value)
	{
		super.setName(value);
		PlayerInfoTable.getInstance().addName(this);
	}
	
	/**
	 * Revives the player and restores experience.<br>
	 * This method calls {@code doRevive()} before applying the power.
	 * @param revivePower The amount of experience to restore.
	 */
	@Override
	public void doRevive(double revivePower)
	{
		doRevive();
		restoreExp(revivePower);
	}
	
	/**
	 * Initiates a resurrection request for a player or their pet.<br>
	 * This method checks if the target is eligible to be revived.<br>
	 * It also prevents conflicting resurrection attempts from occurring simultaneously.
	 * @param reviver The {@code Player} who is attempting to perform the resurrection.
	 * @param pet A boolean indicating if the request is for a pet rather than a player.
	 * @param power The amount of power used to calculate the restoration percentage.
	 */
	public void reviveRequest(Player reviver, boolean pet, int power)
	{
		if (isResurrectionBlocked())
		{
			return;
		}
		
		if (_reviveRequested == 1)
		{
			if (_revivePet == pet)
			{
				reviver.sendPacket(SystemMessageId.RESURRECTION_HAS_ALREADY_BEEN_PROPOSED); // Resurrection is already been proposed.
			}
			else if (pet)
			{
				reviver.sendPacket(SystemMessageId.A_PET_CANNOT_BE_RESURRECTED_WHILE_IT_S_OWNER_IS_IN_THE_PROCESS_OF_RESURRECTING); // A pet cannot be resurrected while it's owner is in the process of resurrecting.
			}
			else
			{
				reviver.sendPacket(SystemMessageId.WHILE_A_PET_IS_BEING_RESURRECTED_IT_CANNOT_HELP_IN_RESURRECTING_ITS_MASTER); // While a pet is attempting to resurrect, it cannot help in resurrecting its master.
			}
			return;
		}
		
		if ((pet && hasPet() && _summon.isDead()) || (!pet && isDead()))
		{
			_reviveRequested = 1;
			int restoreExp = 0;
			_revivePower = Formulas.calculateSkillResurrectRestorePercent(power, reviver);
			restoreExp = (int) Math.round(((_expBeforeDeath - getExp()) * _revivePower) / 100);
			_revivePet = pet;
			if (_hasCharmOfCourage)
			{
				final ConfirmDlg dlg = new ConfirmDlg(SystemMessageId.YOUR_CHARM_OF_COURAGE_IS_TRYING_TO_RESURRECT_YOU_WOULD_YOU_LIKE_TO_RESURRECT_NOW.getId());
				dlg.addTime(60000);
				sendPacket(dlg);
				return;
			}
			
			final ConfirmDlg dlg = new ConfirmDlg(SystemMessageId.C1_IS_MAKING_AN_ATTEMPT_TO_RESURRECT_YOU_IF_YOU_CHOOSE_THIS_PATH_S2_EXPERIENCE_POINTS_WILL_BE_RETURNED_TO_YOU_DO_YOU_WANT_TO_BE_RESURRECTED.getId());
			dlg.getSystemMessage().addPcName(reviver);
			dlg.getSystemMessage().addString(Integer.toString(restoreExp));
			sendPacket(dlg);
		}
	}
	
	/**
	 * Processes the resurrection of a player or their pet.<br>
	 * This method checks if a revive is requested and valid.<br>
	 * It restores health, mana, and cp based on defined percentages.
	 * @param answer The response value to determine if the revive action should proceed.
	 */
	public void reviveAnswer(int answer)
	{
		if ((_reviveRequested != 1) || (!isDead() && !_revivePet) || (_revivePet && hasPet() && !_summon.isDead()))
		{
			return;
		}
		
		if (answer == 1)
		{
			if (!_revivePet)
			{
				if (_revivePower != 0)
				{
					doRevive(_revivePower);
				}
				else
				{
					doRevive();
				}
			}
			else if (hasPet())
			{
				if (_revivePower != 0)
				{
					_summon.doRevive(_revivePower);
				}
				else
				{
					_summon.doRevive();
				}
			}
		}
		
		_revivePet = false;
		_reviveRequested = 0;
		_revivePower = 0;
	}
	
	/**
	 * Checks if a revive has been requested.
	 * @return {@code true} if the revive request is active, {@code false} otherwise.
	 */
	public boolean isReviveRequested()
	{
		return _reviveRequested == 1;
	}
	
	/**
	 * Checks if the pet is currently in the process of being revived.
	 * @return {@code true} if the pet is reviving, {@code false} otherwise.
	 */
	public boolean isRevivingPet()
	{
		return _revivePet;
	}
	
	/**
	 * Resets the revival request status.<br>
	 * Sets {@code _reviveRequested} and {@code _revivePower} to {@code 0}.
	 */
	public void removeReviving()
	{
		_reviveRequested = 0;
		_revivePower = 0;
	}
	
	/**
	 * Handles the logic for when an action request is processed.<br>
	 * This method removes spawn and teleport protections from the player.<br>
	 * It also checks if any pets or servitors need to be restored based on configuration.
	 */
	public void onActionRequest()
	{
		if (isSpawnProtected())
		{
			setSpawnProtection(false);
			if (!isInsideZone(ZoneId.PEACE))
			{
				sendPacket(SystemMessageId.YOU_ARE_NO_LONGER_PROTECTED_FROM_AGGRESSIVE_MONSTERS);
			}
			
			final int objectId = getObjectId();
			if (PlayerConfig.RESTORE_SERVITOR_ON_RECONNECT && !hasSummon() && SummonInfoTable.getInstance().getServitors().containsKey(objectId))
			{
				SummonInfoTable.getInstance().restoreServitor(this);
			}
			
			if (PlayerConfig.RESTORE_PET_ON_RECONNECT && !hasSummon() && SummonInfoTable.getInstance().getPets().containsKey(objectId))
			{
				SummonInfoTable.getInstance().restorePet(this);
			}
		}
		
		if (isTeleportProtected())
		{
			setTeleportProtection(false);
			if (!isInsideZone(ZoneId.PEACE))
			{
				sendMessage("Teleport spawn protection ended.");
			}
		}
	}
	
	/**
	 * Retrieves the current expertise level of the player.<br>
	 * This method fetches the skill level for ID {@code 239}.<br>
	 * It returns {@code 0} if the level is negative.
	 * @return The integer value representing the expertise level.
	 */
	public int getExpertiseLevel()
	{
		return getSkillLevel(239);
	}
	
	/**
	 * Teleports the actor to a specific location.<br>
	 * This method handles vehicle dismounting and height adjustments during teleportation.
	 * @param loc The destination {@code ILocational} object.
	 * @param allowRandomOffset Whether to apply a random offset to the destination coordinates.
	 */
	@Override
	public void teleToLocation(ILocational loc, boolean allowRandomOffset)
	{
		if ((_vehicle != null) && !_vehicle.isTeleporting())
		{
			setVehicle(null);
		}
		
		if (isFlyingMounted() && (loc.getZ() < -1005))
		{
			super.teleToLocation(loc.getX(), loc.getY(), -1005, loc.getHeading());
		}
		
		super.teleToLocation(loc, allowRandomOffset);
	}
	
	/**
	 * This method is called when the player character is teleported.<br>
	 * It updates the last known server position and revalidates the current zone.<br>
	 * It also handles pet behavior, clears tamed beasts, and stops active auto-play tasks.
	 */
	@Override
	public synchronized void onTeleported()
	{
		super.onTeleported();
		
		if (isInAirShip())
		{
			getAirShip().sendInfo(this);
		}
		else // Update last player position upon teleport.
		{
			setLastServerPosition(getX(), getY(), getZ());
		}
		
		// Force a revalidation
		revalidateZone(true);
		
		checkItemRestriction();
		
		if ((PlayerConfig.PLAYER_TELEPORT_PROTECTION > 0) && !_inOlympiadMode)
		{
			setTeleportProtection(true);
		}
		
		// Trained beast is lost after teleport.
		if (_tamedBeast != null)
		{
			for (TamedBeast tamedBeast : _tamedBeast)
			{
				tamedBeast.deleteMe();
			}
			
			_tamedBeast.clear();
		}
		
		// Modify the position of the pet if necessary.
		if (_summon != null)
		{
			_summon.setFollowStatus(false);
			_summon.teleToLocation(getLocation(), false);
			((SummonAI) _summon.getAI()).setStartFollowController(true);
			_summon.setFollowStatus(true);
			_summon.updateAndBroadcastStatus(0);
		}
		
		// show movie if available
		if (_movieHolder != null)
		{
			sendPacket(new ExStartScenePlayer(_movieHolder.getMovie()));
		}
		
		// Stop auto play.
		if (AutoPlayConfig.ENABLE_AUTO_PLAY)
		{
			AutoPlayTaskManager.getInstance().stopAutoPlay(this);
			AutoUseTaskManager.getInstance().stopAutoUseTask(this);
		}
		
		// Send info to nearby players.
		broadcastInfo();
	}
	
	/**
	 * Sets whether the character is currently in the process of teleporting.<br>
	 * This state helps manage movement and interaction logic during transitions.
	 * @param teleport The {@code boolean} value to set for the teleporting state.
	 */
	@Override
	public void setTeleporting(boolean teleport)
	{
		setTeleporting(teleport, true);
	}
	
	/**
	 * Updates the teleporting status of the actor.<br>
	 * This method also manages the {@code TeleportWatchdogTask} if enabled.
	 * @param teleport Set to {@code true} to start teleporting or {@code false} to stop it.
	 * @param useWatchDog Set to {@code true} to enable the watchdog timer logic.
	 */
	public void setTeleporting(boolean teleport, boolean useWatchDog)
	{
		super.setTeleporting(teleport);
		if (!useWatchDog)
		{
			return;
		}
		
		if (teleport)
		{
			if ((_teleportWatchdog == null) && (PlayerConfig.TELEPORT_WATCHDOG_TIMEOUT > 0))
			{
				synchronized (this)
				{
					_teleportWatchdog = ThreadPool.schedule(new TeleportWatchdogTask(this), PlayerConfig.TELEPORT_WATCHDOG_TIMEOUT * 1000);
				}
			}
		}
		else if (_teleportWatchdog != null)
		{
			_teleportWatchdog.cancel(false);
			_teleportWatchdog = null;
		}
	}
	
	/**
	 * Updates the last known server position of the actor.<br>
	 * This method sets the {@code x}, {@code y}, and {@code z} coordinates.
	 * @param x The new X coordinate.
	 * @param y The new Y coordinate.
	 * @param z The new Z coordinate.
	 */
	public void setLastServerPosition(int x, int y, int z)
	{
		_lastServerPosition.setXYZ(x, y, z);
	}
	
	/**
	 * Retrieves the last known position of the server.<br>
	 * This method returns the coordinates stored in {@code _lastServerPosition}.
	 * @return the last recorded {@code Location} object.
	 */
	public Location getLastServerPosition()
	{
		return _lastServerPosition;
	}
	
	/**
	 * Sets whether the blink effect is currently active.<br>
	 * This updates the {@code _blinkActive} state for the actor.
	 * @param value The boolean state to set for the blink effect.
	 */
	public void setBlinkActive(boolean value)
	{
		_blinkActive.set(value);
	}
	
	/**
	 * Checks if the blink effect is currently active.
	 * @return {@code true} if the blink is active, {@code false} otherwise.
	 */
	public boolean isBlinkActive()
	{
		return _blinkActive.get();
	}
	
	/**
	 * Adds experience and skill points to the character.<br>
	 * This method updates the player's stats safely using a lock.
	 * @param addToExp The amount of experience to add.
	 * @param addToSp The amount of skill points to add.
	 */
	@Override
	public void addExpAndSp(double addToExp, double addToSp)
	{
		synchronized (_expSpLock)
		{
			getStat().addExpAndSp(addToExp, addToSp, false);
		}
	}
	
	/**
	 * Updates the experience and skill points for the character.<br>
	 * This method handles the calculation based on the provided values.
	 * @param addToExp The amount of experience to add.
	 * @param addToSp The amount of skill points to add.
	 * @param useVitality Whether to use vitality for the calculation.
	 */
	public void addExpAndSp(double addToExp, double addToSp, boolean useVitality)
	{
		synchronized (_expSpLock)
		{
			getStat().addExpAndSp(addToExp, addToSp, useVitality);
		}
	}
	
	/**
	 * Removes experience and skill points from the player.<br>
	 * This method updates the {@code PlayerStat} of the actor.
	 * @param removeExp The amount of experience to subtract.
	 * @param removeSp The amount of skill points to subtract.
	 */
	public void removeExpAndSp(long removeExp, long removeSp)
	{
		getStat().removeExpAndSp(removeExp, removeSp, true);
	}
	
	/**
	 * Removes experience and skill points from the character.<br>
	 * This method updates the player's stats based on the provided values.<br>
	 * It can optionally send a notification message to the player.
	 * @param removeExp The amount of experience to subtract.
	 * @param removeSp The amount of skill points to subtract.
	 * @param sendMessage Whether to notify the player about this change.
	 */
	public void removeExpAndSp(long removeExp, long removeSp, boolean sendMessage)
	{
		getStat().removeExpAndSp(removeExp, removeSp, sendMessage);
	}
	
	/**
	 * Reduces the current health points of the actor.<br>
	 * This method handles damage calculation based on the provided skill and status.<br>
	 * It also notifies any tamed beasts if the owner is attacked.
	 * @param value The amount of health to reduce.
	 * @param attacker The {@code Creature} performing the attack.
	 * @param awake Whether the actor is currently awake.
	 * @param isDOT Whether the damage is a Damage Over Time effect.
	 * @param skill The {@code Skill} object used for the attack, or {@code null}.
	 */
	@Override
	public void reduceCurrentHp(double value, Creature attacker, boolean awake, boolean isDOT, Skill skill)
	{
		if (skill != null)
		{
			getStatus().reduceHp(value, attacker, awake, isDOT, skill.isToggle(), skill.getDmgDirectlyToHP());
		}
		else
		{
			getStatus().reduceHp(value, attacker, awake, isDOT, false, false);
		}
		
		// Notify the tamed beast of attacks.
		if (_tamedBeast != null)
		{
			for (TamedBeast tamedBeast : _tamedBeast)
			{
				tamedBeast.onOwnerGotAttacked(attacker);
			}
		}
	}
	
	/**
	 * Sends a snoop message to all registered listeners.<br>
	 * This method creates a new {@code Snoop} object and broadcasts it along with the provided packet.
	 * @param type The category of the snoop message.
	 * @param name The name associated with the snoop.
	 * @param text The content of the snoop message.
	 * @param cs The {@code CreatureSay} packet to be sent to listeners.
	 */
	public void broadcastSnoop(ChatType type, String name, String text, CreatureSay cs)
	{
		if (_snoopListener.isEmpty())
		{
			return;
		}
		
		final Snoop sn = new Snoop(getObjectId(), getName(), type, name, text);
		for (Player pci : _snoopListener)
		{
			if (pci != null)
			{
				pci.sendPacket(cs);
				pci.sendPacket(sn);
			}
		}
	}
	
	/**
	 * Adds a {@code Player} to the snoop listener list.<br>
	 * This method ensures that the player is only added if they are not already present.
	 * @param pci The {@code Player} object to add.
	 */
	public void addSnooper(Player pci)
	{
		_snoopListener.add(pci);
	}
	
	/**
	 * Removes the player from the snoop listener.<br>
	 * This stops the system from tracking this specific player's actions.
	 * @param pci The {@code Player} object to remove.
	 */
	public void removeSnooper(Player pci)
	{
		_snoopListener.remove(pci);
	}
	
	/**
	 * Adds a player to the list of snooped players.<br>
	 * This method checks if the {@code Player} is already present before adding it.
	 * @param pci The {@code Player} object to be added.
	 */
	public void addSnooped(Player pci)
	{
		_snoopedPlayer.add(pci);
	}
	
	/**
	 * Removes a player from the list of snooped players.<br>
	 * This method updates the internal tracking for {@code _snoopedPlayer}.
	 * @param pci The {@code Player} to remove from the snooping list.
	 */
	public void removeSnooped(Player pci)
	{
		_snoopedPlayer.remove(pci);
	}
	
	/**
	 * Adds a specific action to the HTML action cache for a given scope.<br>
	 * This method stores the {@code action} string in the internal map.
	 * @param scope The {@code HtmlActionScope} that defines where the action belongs.
	 * @param action The name of the action to be added.
	 */
	public void addHtmlAction(HtmlActionScope scope, String action)
	{
		synchronized (_htmlActionCaches)
		{
			_htmlActionCaches[scope.ordinal()].add(action);
		}
	}
	
	/**
	 * Clears the cached HTML actions for a specific scope.<br>
	 * This method removes all entries from the internal cache associated with the provided {@code HtmlActionScope}.
	 * @param scope The {@code HtmlActionScope} used to identify which cache to clear.
	 */
	public void clearHtmlActions(HtmlActionScope scope)
	{
		synchronized (_htmlActionCaches)
		{
			_htmlActionCaches[scope.ordinal()].clear();
		}
	}
	
	/**
	 * Sets the origin object ID for an HTML action within a specific scope.<br>
	 * This method updates the internal mapping for the provided {@code HtmlActionScope}.<br>
	 * It ensures that the {@code npcObjId} is not less than {@code 0}.
	 * @param scope The {@code HtmlActionScope} to update.
	 * @param npcObjId The unique identifier of the NPC object.
	 */
	public void setHtmlActionOriginObjectId(HtmlActionScope scope, int npcObjId)
	{
		if (npcObjId < 0)
		{
			throw new IllegalArgumentException();
		}
		
		_htmlActionOriginObjectIds[scope.ordinal()] = npcObjId;
	}
	
	/**
	 * Retrieves the ID of the last object that triggered an HTML action.<br>
	 * This value is used to track the origin of specific UI interactions.
	 * @return the {@code int} identifier of the last source object.
	 */
	public int getLastHtmlActionOriginId()
	{
		return _lastHtmlActionOriginObjId;
	}
	
	/**
	 * Checks if the given action is valid based on a collection of cached actions.<br>
	 * It compares the {@code action} against each entry in {@code actionIter}.<br>
	 * The method returns {@code true} if a match is found or if the action starts with a known prefix.
	 * @param actionIter The collection of allowed HTML actions to check against.
	 * @param action The specific action string to validate.
	 * @return {@code true} if the action is valid, otherwise {@code false}.
	 */
	private boolean validateHtmlAction(Iterable<String> actionIter, String action)
	{
		for (String cachedAction : actionIter)
		{
			final int length = cachedAction.length();
			if (cachedAction.charAt(length - 1) == AbstractHtmlPacket.VAR_PARAM_START_CHAR)
			{
				if (action.startsWith(cachedAction.substring(0, length - 1).trim()))
				{
					return true;
				}
			}
			else if (cachedAction.equals(action))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if the provided action matches a cached HTML action.<br>
	 * It compares the input string against all stored actions.
	 * @param action The action string to validate.
	 * @return The object ID of the matching origin, or -1 if no match is found.
	 */
	public int validateHtmlAction(String action)
	{
		synchronized (_htmlActionCaches)
		{
			for (int i = 0; i < _htmlActionCaches.length; ++i)
			{
				if (validateHtmlAction(_htmlActionCaches[i], action))
				{
					_lastHtmlActionOriginObjId = _htmlActionOriginObjectIds[i];
					return _lastHtmlActionOriginObjId;
				}
			}
		}
		
		return -1;
	}
	
	/**
	 * Checks if an action can be performed on a specific item.<br>
	 * It verifies ownership, current usage status, and special restrictions.
	 * @param objectId The unique identifier of the item to check.
	 * @param itemProcessType The type of operation being attempted on the item.
	 * @return {@code true} if the action is allowed, {@code false} otherwise.
	 */
	public boolean validateItemManipulation(int objectId, ItemProcessType itemProcessType)
	{
		final Item item = _inventory.getItemByObjectId(objectId);
		final int myId = getObjectId();
		if ((item == null) || (item.getOwnerId() != myId))
		{
			LOGGER.finest(myId + ": player tried to " + itemProcessType + " item he is not owner of.");
			return false;
		}
		
		// Pet is summoned and not the item that summoned the pet AND not the buggle from strider you're mounting.
		if ((hasSummon() && (_summon.getControlObjectId() == objectId)) || (_mountObjectID == objectId))
		{
			return false;
		}
		
		if (_activeEnchantItemId == objectId)
		{
			return false;
		}
		
		if (CursedWeaponsManager.getInstance().isCursed(item.getId()))
		{
			// Can not trade a cursed weapon.
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks if the actor is currently inside a boat.<br>
	 * This method returns {@code true} if the vehicle is not {@code null} and is a boat.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the actor is in a boat, {@code false} otherwise.
	 */
	public boolean isInBoat()
	{
		return (_vehicle != null) && _vehicle.isBoat();
	}
	
	/**
	 * Retrieves the {@code Boat} associated with this actor.<br>
	 * This method casts the internal vehicle object to a {@code Boat}.
	 * @return the {@code Boat} instance.
	 */
	public Boat getBoat()
	{
		return (Boat) _vehicle;
	}
	
	/**
	 * Checks if the current actor is currently on an airship.<br>
	 * This method verifies that a vehicle exists and is of the airship type.
	 * @return {@code true} if the actor is on an airship, {@code false} otherwise.
	 */
	public boolean isInAirShip()
	{
		return (_vehicle != null) && _vehicle.isAirShip();
	}
	
	/**
	 * Retrieves the {@code AirShip} associated with this entity.<br>
	 * This method casts the internal vehicle object to an {@code AirShip}.
	 * @return the {@code AirShip} instance.
	 */
	public AirShip getAirShip()
	{
		return (AirShip) _vehicle;
	}
	
	/**
	 * Retrieves the current vehicle associated with this actor.
	 * @return the {@code Vehicle} object, or {@code null} if no vehicle is mounted.
	 */
	public Vehicle getVehicle()
	{
		return _vehicle;
	}
	
	/**
	 * Sets the current {@code Vehicle} for this actor.<br>
	 * If the new value is {@code null}, it removes this actor from the previous vehicle.
	 * @param v The {@code Vehicle} to assign.
	 */
	public void setVehicle(Vehicle v)
	{
		if ((v == null) && (_vehicle != null))
		{
			_vehicle.removePassenger(this);
		}
		
		_vehicle = v;
	}
	
	/**
	 * Checks if the actor is currently inside a vehicle.<br>
	 * Returns {@code true} if the actor is in a vehicle.<br>
	 * Returns {@code false} otherwise.
	 * @return {@code true} if the actor is in a vehicle, {@code false} otherwise.
	 */
	public boolean isInVehicle()
	{
		return _vehicle != null;
	}
	
	/**
	 * Sets whether the actor is currently in a crystallized state.<br>
	 * This updates the {@code _inCrystallize} flag for the entity.
	 * @param inCrystallize The new crystallization status to set.
	 */
	public void setInCrystallize(boolean inCrystallize)
	{
		_inCrystallize = inCrystallize;
	}
	
	/**
	 * Checks if the character is currently in a crystallized state.
	 * @return {@code true} if the character is crystallized, {@code false} otherwise.
	 */
	public boolean isInCrystallize()
	{
		return _inCrystallize;
	}
	
	/**
	 * Retrieves the current position of the actor while inside a vehicle.
	 * @return the {@code Location} of the vehicle.
	 */
	public Location getInVehiclePosition()
	{
		return _inVehiclePosition;
	}
	
	/**
	 * Sets the current position of the actor while it is inside a vehicle.<br>
	 * This updates the {@code _inVehiclePosition} field with the provided coordinates.
	 * @param pt The new {@code Location} to set for the vehicle position.
	 */
	public void setInVehiclePosition(Location pt)
	{
		_inVehiclePosition = pt;
	}
	
	/**
	 * Performs a full cleanup of the player's state.<br>
	 * This method handles logout logic including database updates and stopping active tasks.<br>
	 * It removes the player from various world systems like parties, clans, and matching rooms.<br>
	 * All inventory items and variables are saved before the player is removed from the world.
	 * @return {@code true} if the deletion process was successful.
	 */
	@Override
	public boolean deleteMe()
	{
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_LOGOUT, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerLogout(this), this);
		}
		
		try
		{
			for (ZoneType zone : ZoneManager.getInstance().getZones(this))
			{
				zone.onPlayerLogoutInside(this);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		// Set the online Flag to True or False and update the characters table of the database with online status and lastAccess (called when login and logout).
		try
		{
			if (!_isOnline)
			{
				LOGGER.log(Level.SEVERE, "deleteMe() called on offline character " + this, new RuntimeException());
			}
			
			setOnlineStatus(false, true);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			if (GeneralConfig.ENABLE_BLOCK_CHECKER_EVENT && (_handysBlockCheckerEventArena != -1))
			{
				HandysBlockCheckerManager.getInstance().onDisconnect(this);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			if (_krateiArena != null)
			{
				_krateiArena.removePlayer(this);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			AerialCleftManager.getInstance().onLogout(this);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			_isOnline = false;
			_offlineMode.setPlayRunning(false);
			abortAttack();
			abortCast();
			stopMove(null);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		// Remove combat flag.
		try
		{
			if (_inventory.getItemByItemId(9819) != null)
			{
				final Fort fort = FortManager.getInstance().getFort(this);
				if (fort != null)
				{
					FortSiegeManager.getInstance().dropCombatFlag(this, fort.getResidenceId());
				}
				else
				{
					final BodyPart bodyPart = BodyPart.fromItem(_inventory.getItemByItemId(9819));
					_inventory.unEquipItemInBodySlot(bodyPart);
					destroyItem(ItemProcessType.DESTROY, _inventory.getItemByItemId(9819), null, true);
				}
			}
			else if (_combatFlagEquippedId)
			{
				TerritoryWarManager.getInstance().dropCombatFlag(this, false, false);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			PartyMatchWaitingList.getInstance().removePlayer(this);
			if (_partyroom != 0)
			{
				final PartyMatchRoom room = PartyMatchRoomList.getInstance().getRoom(_partyroom);
				if (room != null)
				{
					room.deleteMember(this);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			if (isFlying())
			{
				removeSkill(CommonSkill.WYVERN_BREATH.getSkill());
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		// Make sure player variables are stored.
		getVariables().saveNow();
		
		// Make sure account variables are stored.
		getAccountVariables().saveNow();
		
		// Recommendations must be saved before task (timer) is canceled.
		try
		{
			storeRecommendations(false);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		// Stop the HP/MP/CP Regeneration task (scheduled tasks).
		try
		{
			stopAllTimers();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			setTeleporting(false);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		// Stop crafting, if in progress.
		try
		{
			RecipeManager.getInstance().requestMakeItemAbort(this);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		// Cancel Attak or Cast.
		try
		{
			setTarget(null);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		if (isChannelized())
		{
			getSkillChannelized().abortChannelization();
		}
		
		// Stop all toggles.
		getEffectList().stopAllToggles();
		
		// Remove from world regions zones.
		final ZoneRegion region = ZoneManager.getInstance().getRegion(this);
		if (region != null)
		{
			region.removeFromZones(this);
		}
		
		// If a Party is in progress, leave it (and festival party).
		if (isInParty())
		{
			try
			{
				leaveParty();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "deleteMe()", e);
			}
		}
		
		_cubics.stopAll();
		
		// Remove the Player from the world.
		try
		{
			decayMe();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		if (OlympiadManager.getInstance().isRegistered(this) || (getOlympiadGameId() != -1))
		{
			OlympiadManager.getInstance().removeDisconnectedCompetitor(this);
		}
		
		// If the Player has Pet, unsummon it.
		if (hasSummon())
		{
			try
			{
				_summon.setRestoreSummon(true);
				
				_summon.unSummon(this);
				
				// Summon has stored its effects to the database during unSummon, so the in-memory cache for this player can be released now.
				SummonEffectTable.getInstance().removeServitorEffects(getObjectId());
				
				// Dead pet wasn't unsummoned, broadcast npcinfo changes (pet will be without owner name - means owner offline).
				if (hasSummon())
				{
					_summon.broadcastNpcInfo(0);
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "deleteMe()", e);
			} // Returns pet to control item.
		}
		
		if (_clan != null)
		{
			// Set the status for pledge member list to OFFLINE.
			try
			{
				final ClanMember clanMember = _clan.getClanMember(getObjectId());
				if (clanMember != null)
				{
					clanMember.setPlayer(null);
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "deleteMe()", e);
			}
		}
		
		if (getActiveRequester() != null)
		{
			// Deals with sudden exit in the middle of transaction.
			setActiveRequester(null);
			cancelActiveTrade();
		}
		
		// If the Player is a GM, remove it from the GM List.
		if (isGM())
		{
			try
			{
				AdminData.getInstance().deleteGm(this);
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "deleteMe()", e);
			}
		}
		
		try
		{
			// Check if the Player is in observer mode to set its position to its position.
			// before entering in observer mode.
			if (_observerMode.isActive())
			{
				setLocationInvisible(_lastLoc);
			}
			
			if (_vehicle != null)
			{
				_vehicle.oustPlayer(this);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		// Remove player from instance.
		final Instance inst = getInstanceWorld();
		if (inst != null)
		{
			try
			{
				inst.onPlayerLogout(this);
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "deleteMe()", e);
			}
		}
		
		// Update database with items in its inventory and remove them from the world.
		try
		{
			_inventory.deleteMe();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		// Update database with items in its warehouse and remove them from the world.
		try
		{
			getWarehouse().deleteMe();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			_freight.deleteMe();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		try
		{
			clearRefund();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "deleteMe()", e);
		}
		
		if (isCursedWeaponEquipped())
		{
			try
			{
				CursedWeaponsManager.getInstance().getCursedWeapon(_cursedWeaponEquippedId).setPlayer(null);
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "deleteMe()", e);
			}
		}
		
		if (_clanId > 0)
		{
			_clan.broadcastToOtherOnlineMembers(new PledgeShowMemberListUpdate(this), this);
			// ClanTable.getInstance().getClan(getClanId()).broadcastToOnlineMembers(new PledgeShowMemberListAdd(this));
		}
		
		for (Player player : _snoopedPlayer)
		{
			player.removeSnooper(this);
		}
		
		for (Player player : _snoopListener)
		{
			player.removeSnooped(this);
		}
		
		try
		{
			_friends.notifyStatus();
			_blockList.playerLogout();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception on deleteMe() notifyFriends: " + e.getMessage(), e);
		}
		
		PlayerAutoSaveTaskManager.getInstance().remove(this);
		
		return super.deleteMe();
	}
	
	// startFishing() was stripped of any pre-fishing related checks, namely the fishing zone check.
	// Also worthy of note is the fact the code to find the hook landing position was also striped.
	// The stripped code was moved into fishing.java.
	// In my opinion it makes more sense for it to be there since all other skill related checks were also there.
	// Last but not least, moving the zone check there, fixed a bug where baits would always be consumed no matter if fishing actualy took place.
	// startFishing() now takes up 3 arguments, wich are acurately described as being the hook landing coordinates.
	/**
	 * Starts the fishing process for the player.<br>
	 * This method stops movement and immobilizes the character.<br>
	 * It determines the fish type based on random levels and grades.
	 * @param x The x-coordinate of the fishing spot.
	 * @param y The y-coordinate of the fishing spot.
	 * @param z The z-coordinate of the fishing spot.
	 */
	public void startFishing(int x, int y, int z)
	{
		stopMove(null);
		setImmobilized(true);
		_fishing = true;
		_fishX = x;
		_fishY = y;
		_fishZ = z;
		
		// broadcastUserInfo();
		// Starts fishing
		final int lvl = getRandomFishLvl();
		final int grade = getRandomFishGrade();
		int group = getRandomFishGroup(grade);
		
		// In the Hot Springs fishing places the Hot Springs Lure hauls in an Old Box from fish level 20 (retail weight 5 against 14 for each other group).
		if ((_lure.getId() == 8548) && (lvl >= 20) && (Rnd.get(47) < 5) && isInHotSpringsFishingPlace(x, y))
		{
			group = 10;
		}
		
		final List<Fish> fish = FishData.getInstance().getFish(lvl, group, grade);
		if ((fish == null) || fish.isEmpty())
		{
			sendMessage("Error - Fish are not defined");
			endFishing(false);
			return;
		}
		
		// Use a copy constructor else the fish data may be over-written below
		_fish = fish.get(Rnd.get(fish.size())).clone();
		fish.clear();
		sendPacket(SystemMessageId.YOU_CAST_YOUR_LINE_AND_START_TO_FISH);
		
		// Night lures only catch at night, ordinary lures only during the day.
		if (GameTimeTaskManager.getInstance().isNight() != _lure.isNightLure())
		{
			_fish.setFishGroup(-1);
		}
		
		// sendMessage("Hook x,y: " + _x + "," + _y + " - Water Z, Player Z:" + _z + ", " + getZ()); //debug line, uncoment to show coordinates used in fishing.
		broadcastPacket(new ExFishingStart(this, _fish.getFishGroup(), x, y, z, _lure.isNightLure()));
		sendPacket(new PlaySound(1, "SF_P_01", 0, 0, 0, 0, 0));
		startLookingForFishTask();
	}
	
	/**
	 * Checks whether a location is in one of the Hot Springs fishing places, retail fishing places 2 to 11.
	 * @param x The x-coordinate of the location.
	 * @param y The y-coordinate of the location.
	 * @return {@code true} if the location is in a Hot Springs fishing place, {@code false} otherwise.
	 */
	private boolean isInHotSpringsFishingPlace(int x, int y)
	{
		for (ZoneType zone : ZoneManager.getInstance().getZones(x, y))
		{
			if ((zone instanceof FishingZone) && zone.getName().startsWith("fishing_place_"))
			{
				final int place = Integer.parseInt(zone.getName().substring(14));
				if ((place >= 2) && (place <= 11))
				{
					return true;
				}
			}
		}
		
		return false;
	}
	
	/**
	 * Stops the active task for searching fish.<br>
	 * This method cancels the {@code _taskForFish} if it is not {@code null}.<br>
	 * It then sets {@code _taskForFish} to {@code null}.
	 */
	public void stopLookingForFishTask()
	{
		if (_taskForFish == null)
		{
			return;
		}
		
		_taskForFish.cancel(false);
		_taskForFish = null;
	}
	
	/**
	 * Starts a background task to handle the fishing process.<br>
	 * This method checks if the player is alive and not already performing this task.<br>
	 * It calculates the necessary delay based on the lure type and fish grade.<br>
	 * Finally, it schedules the {@code LookingForFishTask} using the {@code ThreadPool}.
	 */
	public void startLookingForFishTask()
	{
		if (!isDead() && (_taskForFish == null))
		{
			int checkDelay = 0;
			boolean isNoob = false;
			boolean isUpperGrade = false;
			if (_lure != null)
			{
				final int lureid = _lure.getId();
				final int fishGrade = _fish.getFishGrade();
				isNoob = fishGrade == 0;
				isUpperGrade = fishGrade == 2;
				if ((lureid == 6519) || (lureid == 6522) || (lureid == 6525) || (lureid == 8505) || (lureid == 8508) || (lureid == 8511))
				{
					checkDelay = _fish.getGutsCheckTime() * 133;
				}
				else if ((lureid == 6520) || (lureid == 6523) || (lureid == 6526) || (lureid == 6528) || ((lureid >= 8505) && (lureid <= 8513)) || ((lureid >= 7610) && (lureid <= 7613)) || ((lureid >= 7807) && (lureid <= 7809)) || ((lureid >= 8484) && (lureid <= 8486)))
				{
					checkDelay = _fish.getGutsCheckTime() * 100;
				}
				else if ((lureid == 6521) || (lureid == 6524) || (lureid == 6527) || (lureid == 8507) || (lureid == 8510) || (lureid == 8513) || (lureid == 8548))
				{
					checkDelay = _fish.getGutsCheckTime() * 66;
				}
			}
			
			_taskForFish = ThreadPool.scheduleAtFixedRate(new LookingForFishTask(this, _fish.getStartCombatTime(), _fish.getFishGuts(), _fish.getFishGroup(), isNoob, isUpperGrade), 10000, checkDelay);
		}
	}
	
	/**
	 * Determines the fish grade based on the lure ID.<br>
	 * It checks the {@code _lure.getId()} to return a specific rank.<br>
	 * Beginner lures return {@code 0}.<br>
	 * Luminous lures return {@code 2}.<br>
	 * All other lures return {@code 1}.
	 * @return The integer grade of the fish.
	 */
	private int getRandomFishGrade()
	{
		switch (_lure.getId())
		{
			case 7807: // green for beginners
			case 7808: // purple for beginners
			case 7809: // yellow for beginners
			case 8486: // prize-winning for beginners
			{
				return 0;
			}
			case 8485: // prize-winning luminous
			case 8506: // green luminous
			case 8509: // purple luminous
			case 8512: // yellow luminous
			{
				return 2;
			}
			default:
			{
				return 1;
			}
		}
	}
	
	/**
	 * Determines the fish type based on the fishing group and lure used.<br>
	 * It uses a random check to select a specific variety of fish.<br>
	 * The result depends on the {@code _lure.getId()} value.
	 * @param group The category of fish to catch, such as novice or normal.
	 * @return The integer ID representing the selected fish type.
	 */
	private int getRandomFishGroup(int group)
	{
		final int check = Rnd.get(100);
		int type = 1;
		switch (group)
		{
			case 0: // fish for novices
			{
				switch (_lure.getId())
				{
					case 7807: // green lure, preferred by fast-moving (nimble) fish (type 5)
					{
						if (check <= 54)
						{
							type = 5;
						}
						else if (check <= 77)
						{
							type = 4;
						}
						else
						{
							type = 6;
						}
						break;
					}
					case 7808: // purple lure, preferred by fat fish (type 4)
					{
						if (check <= 54)
						{
							type = 4;
						}
						else if (check <= 77)
						{
							type = 6;
						}
						else
						{
							type = 5;
						}
						break;
					}
					case 7809: // yellow lure, preferred by ugly fish (type 6)
					{
						if (check <= 54)
						{
							type = 6;
						}
						else if (check <= 77)
						{
							type = 5;
						}
						else
						{
							type = 4;
						}
						break;
					}
					case 8486: // prize-winning fishing lure for beginners
					{
						if (check <= 33)
						{
							type = 4;
						}
						else if (check <= 66)
						{
							type = 5;
						}
						else
						{
							type = 6;
						}
						break;
					}
				}
				break;
			}
			case 1: // normal fish
			{
				switch (_lure.getId())
				{
					case 7610:
					case 7611:
					case 7612:
					case 7613:
					{
						type = 3;
						break;
					}
					case 6519: // all theese lures (green) are prefered by fast-moving (nimble) fish (type 1)
					case 8505:
					case 6520:
					case 6521:
					case 8507:
					{
						if (check <= 54)
						{
							type = 1;
						}
						else if (check <= 74)
						{
							type = 0;
						}
						else if (check <= 94)
						{
							type = 2;
						}
						else
						{
							type = 3;
						}
						break;
					}
					case 6522: // all theese lures (purple) are prefered by fat fish (type 0)
					case 8508:
					case 6523:
					case 6524:
					case 8510:
					{
						if (check <= 54)
						{
							type = 0;
						}
						else if (check <= 74)
						{
							type = 1;
						}
						else if (check <= 94)
						{
							type = 2;
						}
						else
						{
							type = 3;
						}
						break;
					}
					case 6525: // all theese lures (yellow) are prefered by ugly fish (type 2)
					case 8511:
					case 6526:
					case 6527:
					case 8513:
					{
						if (check <= 55)
						{
							type = 2;
						}
						else if (check <= 74)
						{
							type = 1;
						}
						else if (check <= 94)
						{
							type = 0;
						}
						else
						{
							type = 3;
						}
						break;
					}
					case 6528: // event lure, same preferences as the prize-winning lure
					case 8548: // Hot Springs lure, even preferences
					case 8484: // prize-winning fishing lure
					{
						if (check <= 33)
						{
							type = 0;
						}
						else if (check <= 66)
						{
							type = 1;
						}
						else
						{
							type = 2;
						}
						break;
					}
				}
				break;
			}
			case 2: // upper grade fish, luminous lure
			{
				switch (_lure.getId())
				{
					case 8506: // green lure, preferred by fast-moving (nimble) fish (type 8)
					{
						if (check <= 54)
						{
							type = 8;
						}
						else if (check <= 77)
						{
							type = 7;
						}
						else
						{
							type = 9;
						}
						break;
					}
					case 8509: // purple lure, preferred by fat fish (type 7)
					{
						if (check <= 54)
						{
							type = 7;
						}
						else if (check <= 77)
						{
							type = 9;
						}
						else
						{
							type = 8;
						}
						break;
					}
					case 8512: // yellow lure, preferred by ugly fish (type 9)
					{
						if (check <= 54)
						{
							type = 9;
						}
						else if (check <= 77)
						{
							type = 8;
						}
						else
						{
							type = 7;
						}
						break;
					}
					case 8485: // prize-winning fishing lure
					{
						if (check <= 33)
						{
							type = 7;
						}
						else if (check <= 66)
						{
							type = 8;
						}
						else
						{
							type = 9;
						}
						break;
					}
				}
			}
		}
		
		return type;
	}
	
	/**
	 * Calculates a random fishing level for the player.<br>
	 * This method considers the Fishing Expertise skill and any active Fisherman's Potion.<br>
	 * It returns a value based on weighted probabilities relative to the current skill level.
	 * @return The calculated random fish level as an {@code int}.
	 */
	private int getRandomFishLvl()
	{
		int skillLevel = getSkillLevel(1315 /* Fishing Expertise */);
		final BuffInfo info = getEffectList().getBuffInfoBySkillId(2274 /* Fisherman's Potion */);
		if (info != null)
		{
			// A potion above the own mastery level has no effect.
			skillLevel = Math.min(skillLevel, (int) info.getSkill().getPower());
		}
		
		if (skillLevel <= 0)
		{
			return 1;
		}
		
		int randomlvl;
		final int check = Rnd.get(100);
		if (check <= 50)
		{
			randomlvl = skillLevel;
		}
		else if (check <= 85)
		{
			randomlvl = skillLevel - 1;
			if (randomlvl <= 0)
			{
				randomlvl = 1;
			}
		}
		else
		{
			randomlvl = skillLevel + 1;
			if (randomlvl > 27)
			{
				randomlvl = 27;
			}
		}
		
		return randomlvl;
	}
	
	/**
	 * Starts the fishing combat process for a player.<br>
	 * This method initializes the {@code Fishing} instance.
	 * @param isNoob Set to {@code true} if the fish is of noob grade.
	 * @param isUpperGrade Set to {@code true} if the fish is of upper grade.
	 */
	public void startFishCombat(boolean isNoob, boolean isUpperGrade)
	{
		// Every night lure fights like a night catch, the fish turns deceptive and reverses reeling and pumping.
		_fishCombat = new Fishing(this, _fish, isNoob, isUpperGrade || _lure.isNightLure(), _lure.getId());
	}
	
	/**
	 * Stops the current fishing activity.<br>
	 * Resets the player's fishing coordinates and status.<br>
	 * Sends a notification to the player based on the result.
	 * @param win The boolean value indicating if the player successfully caught the fish.
	 */
	public void endFishing(boolean win)
	{
		_fishing = false;
		_fishX = 0;
		_fishY = 0;
		_fishZ = 0;
		
		// broadcastUserInfo();
		if (_fishCombat == null)
		{
			sendPacket(SystemMessageId.THE_BAIT_HAS_BEEN_LOST_BECAUSE_THE_FISH_GOT_AWAY);
		}
		
		_fishCombat = null;
		_lure = null;
		
		// Ends fishing
		broadcastPacket(new ExFishingEnd(win, this));
		sendPacket(SystemMessageId.YOU_REEL_YOUR_LINE_IN_AND_STOP_FISHING);
		setImmobilized(false);
		stopLookingForFishTask();
	}
	
	/**
	 * Retrieves the current fish combat status.<br>
	 * This value indicates if the player is currently engaged in a fishing battle.
	 * @return the {@code Fishing} object representing the current combat state.
	 */
	public Fishing getFishCombat()
	{
		return _fishCombat;
	}
	
	/**
	 * Retrieves the current fish count.
	 * @return The number of fish caught.
	 */
	public int getFishX()
	{
		return _fishX;
	}
	
	/**
	 * Retrieves the current Y coordinate of the fish.
	 * @return the {@code int} value representing the vertical position.
	 */
	public int getFishY()
	{
		return _fishY;
	}
	
	/**
	 * Retrieves the current amount of fish currency. This value represents the total {@code Z} earned from fishing.
	 * @return The current amount of fish currency as an {@code int}.
	 */
	public int getFishZ()
	{
		return _fishZ;
	}
	
	/**
	 * Sets the current lure for the actor.<br>
	 * This method updates the {@code _lure} field with the provided item.
	 * @param lure The {@code Item} to be set as the lure.
	 */
	public void setLure(Item lure)
	{
		_lure = lure;
	}
	
	/**
	 * Retrieves the current lure item.
	 * @return the {@code Item} object representing the lure.
	 */
	public Item getLure()
	{
		return _lure;
	}
	
	/**
	 * Retrieves the maximum inventory capacity for the player.<br>
	 * This value depends on the player's race and GM status.<br>
	 * It also includes bonuses from the {@code Stat.INV_LIM} stat.
	 * @return the total inventory limit as an {@code int}.
	 */
	public int getInventoryLimit()
	{
		int ivlim;
		if (isGM())
		{
			ivlim = PlayerConfig.INVENTORY_MAXIMUM_GM;
		}
		else
		{
			ivlim = getRace() == Race.DWARF ? PlayerConfig.INVENTORY_MAXIMUM_DWARF : PlayerConfig.INVENTORY_MAXIMUM_NO_DWARF;
		}
		
		return ivlim += (int) getStat().getValue(Stat.INV_LIM, 0);
	}
	
	/**
	 * Retrieves the total warehouse slot limit for the player.<br>
	 * The base limit depends on whether the character is a {@code DWARF}.<br>
	 * It also adds any bonus slots from the {@code STORAGE_PRIVATE} stat.
	 * @return The total number of available warehouse slots as an {@code int}.
	 */
	public int getWareHouseLimit()
	{
		return (getRace() == Race.DWARF ? PlayerConfig.WAREHOUSE_SLOTS_DWARF : PlayerConfig.WAREHOUSE_SLOTS_NO_DWARF) + (int) getStat().getValue(Stat.WH_LIM, 0);
	}
	
	/**
	 * Retrieves the maximum number of items a player can sell in a private store.<br>
	 * This value depends on the player's race and their current trade sell stat.
	 * @return The total calculated limit for private store sales.
	 */
	public int getPrivateSellStoreLimit()
	{
		return (getRace() == Race.DWARF ? PlayerConfig.MAX_PVTSTORESELL_SLOTS_DWARF : PlayerConfig.MAX_PVTSTORESELL_SLOTS_OTHER) + (int) getStat().getValue(Stat.P_SELL_LIM, 0);
	}
	
	/**
	 * Retrieves the maximum number of items a player can buy from a private store.<br>
	 * This value depends on the player's race and their current trade buy stat.
	 * @return The total calculated purchase limit as an {@code int}.
	 */
	public int getPrivateBuyStoreLimit()
	{
		return (getRace() == Race.DWARF ? PlayerConfig.MAX_PVTSTOREBUY_SLOTS_DWARF : PlayerConfig.MAX_PVTSTOREBUY_SLOTS_OTHER) + (int) getStat().getValue(Stat.P_BUY_LIM, 0);
	}
	
	/**
	 * Retrieves the unique identifier of the mount NPC.<br>
	 * This value identifies which specific mount is currently being used.
	 * @return The {@code int} ID of the mount NPC.
	 */
	public int getMountNpcId()
	{
		return _mountNpcId;
	}
	
	/**
	 * Retrieves the P. Atk. of the ridden mount, the rider's worn items do not count.<br>
	 * A rider more than 5 levels below the mount loses 50% plus 5% per additional level.
	 * @return the ridden P. Atk., or 0 when not riding a mount with ride stats.
	 */
	public double getRidePAtk()
	{
		final PetLevelData data = getRideData();
		if ((data == null) || (data.getPAtkOnRide() <= 0))
		{
			return 0;
		}
		
		final int levelGap = getMountLevel() - getLevel();
		return (levelGap > 5) ? data.getPAtkOnRide() * Math.max(0, 0.5 - (0.05 * (levelGap - 6))) : data.getPAtkOnRide();
	}
	
	/**
	 * Retrieves the M. Atk. of the ridden mount, the rider's worn items do not count.
	 * @return the ridden M. Atk., or 0 when not riding a mount with ride stats.
	 */
	public double getRideMAtk()
	{
		final PetLevelData data = getRideData();
		return (data == null) ? 0 : data.getMAtkOnRide();
	}
	
	/**
	 * Retrieves the attack speed of the ridden mount, the rider's worn items do not count.
	 * @return the ridden attack speed, or 0 when not riding a mount with ride stats.
	 */
	public double getRideAttackSpeed()
	{
		final PetLevelData data = getRideData();
		return (data == null) ? 0 : data.getAttackSpeedOnRide();
	}
	
	/**
	 * Retrieves the level data of the ridden mount.
	 * @return the {@code PetLevelData} of the mount, or {@code null} when not riding.
	 */
	private PetLevelData getRideData()
	{
		return isMounted() ? PetData.getInstance().getPetLevelData(getMountNpcId(), getMountLevel()) : null;
	}
	
	/**
	 * Retrieves the current level of the player's mount.
	 * @return The integer value representing the mount level.
	 */
	public int getMountLevel()
	{
		return _mountLevel;
	}
	
	/**
	 * Updates the unique identifier for the current mount.<br>
	 * This method sets the {@code _mountObjectID} field to a new value.
	 * @param newID The new ID to assign to the mount.
	 */
	public void setMountObjectID(int newID)
	{
		_mountObjectID = newID;
	}
	
	/**
	 * Retrieves the unique identifier of the current mount.<br>
	 * This value represents the {@code objectId} of the mount being ridden.
	 * @return The {@code int} ID of the mount.
	 */
	public int getMountObjectID()
	{
		return _mountObjectID;
	}
	
	/**
	 * Retrieves the skill currently being used by the player.
	 * @return the {@code SkillUseHolder} object for the current skill or {@code null} if no skill is active.
	 */
	public SkillUseHolder getCurrentSkill()
	{
		return _currentSkill;
	}
	
	/**
	 * Updates the current skill being used by the actor.<br>
	 * This method creates a new {@code SkillUseHolder} if the provided skill is not {@code null}.
	 * @param currentSkill The {@code Skill} object to set as the active skill.
	 * @param ctrlPressed A boolean indicating if the {@code Ctrl} key is pressed.
	 * @param shiftPressed A boolean indicating if the {@code Shift} key is pressed.
	 */
	public void setCurrentSkill(Skill currentSkill, boolean ctrlPressed, boolean shiftPressed)
	{
		if (currentSkill == null)
		{
			_currentSkill = null;
			return;
		}
		
		_currentSkill = new SkillUseHolder(currentSkill, null, ctrlPressed, shiftPressed, null);
	}
	
	/**
	 * Retrieves the current skill being used by the pet.
	 * @return the {@code SkillUseHolder} of the active pet skill or {@code null} if none.
	 */
	public SkillUseHolder getCurrentPetSkill()
	{
		return _currentPetSkill;
	}
	
	/**
	 * Updates the current skill being used by a pet.<br>
	 * This method sets the active {@code SkillUseHolder}.<br>
	 * If the provided {@code Skill} is {@code null}, it clears the current skill.
	 * @param currentSkill The {@code Skill} to be assigned to the pet.
	 * @param ctrlPressed Indicates if the {@code Ctrl} key is currently pressed.
	 * @param shiftPressed Indicates if the {@code Shift} key is currently pressed.
	 */
	public void setCurrentPetSkill(Skill currentSkill, boolean ctrlPressed, boolean shiftPressed)
	{
		if (currentSkill == null)
		{
			_currentPetSkill = null;
			return;
		}
		
		_currentPetSkill = new SkillUseHolder(currentSkill, null, ctrlPressed, shiftPressed, null);
	}
	
	/**
	 * Retrieves the skill currently waiting in the queue.<br>
	 * This method returns the {@code SkillUseHolder} object for the next skill to be executed.
	 * @return the current {@code SkillUseHolder} or {@code null} if no skill is queued.
	 */
	public SkillUseHolder getQueuedSkill()
	{
		return _queuedSkill;
	}
	
	/**
	 * Sets the skill that is currently queued for use.<br>
	 * If {@code queuedSkill} is {@code null}, it clears the current queue.<br>
	 * Otherwise, it creates a new {@code SkillUseHolder} with the provided details.
	 * @param queuedSkill The {@code Skill} to be executed next.
	 * @param item The {@code Item} used to trigger the skill.
	 * @param ctrlPressed Whether the {@code Ctrl} key was held during activation.
	 * @param shiftPressed Whether the {@code Shift} key was held during activation.
	 */
	public void setQueuedSkill(Skill queuedSkill, Item item, boolean ctrlPressed, boolean shiftPressed)
	{
		if (queuedSkill == null)
		{
			_queuedSkill = null;
			return;
		}
		
		// The selected point is cleared by the cast that runs before the queued one.
		_queuedSkill = new SkillUseHolder(queuedSkill, item, ctrlPressed, shiftPressed, queuedSkill.getTargetType() == TargetType.GROUND ? _currentSkillWorldPosition : null);
	}
	
	/**
	 * Checks if the actor is currently under a jail punishment.<br>
	 * This method verifies punishments for the character, account, IP address, and hardware ID.
	 * @return {@code true} if any of these identifiers are jailed, {@code false} otherwise.
	 */
	public boolean isJailed()
	{
		if (PunishmentManager.getInstance().hasPunishment(getObjectId(), PunishmentAffect.CHARACTER, PunishmentType.JAIL) || PunishmentManager.getInstance().hasPunishment(getAccountName(), PunishmentAffect.ACCOUNT, PunishmentType.JAIL) || PunishmentManager.getInstance().hasPunishment(getIPAddress(), PunishmentAffect.IP, PunishmentType.JAIL))
		{
			return true;
		}
		
		if (_client == null)
		{
			return false;
		}
		
		final ClientHardwareInfoHolder hwInfo = _client.getHardwareInfo();
		return (hwInfo != null) && PunishmentManager.getInstance().hasPunishment(hwInfo.getMacAddress(), PunishmentAffect.HWID, PunishmentType.JAIL);
	}
	
	/**
	 * Checks if the player is currently restricted from using chat.<br>
	 * This method verifies punishments for the character, account, IP address, and hardware ID.
	 * @return {@code true} if any of these identifiers are banned from chatting, {@code false} otherwise.
	 */
	public boolean isChatBanned()
	{
		if (PunishmentManager.getInstance().hasPunishment(getObjectId(), PunishmentAffect.CHARACTER, PunishmentType.CHAT_BAN) || PunishmentManager.getInstance().hasPunishment(getAccountName(), PunishmentAffect.ACCOUNT, PunishmentType.CHAT_BAN) || PunishmentManager.getInstance().hasPunishment(getIPAddress(), PunishmentAffect.IP, PunishmentType.CHAT_BAN))
		{
			return true;
		}
		
		if (_client == null)
		{
			return false;
		}
		
		final ClientHardwareInfoHolder hwInfo = _client.getHardwareInfo();
		return (hwInfo != null) && PunishmentManager.getInstance().hasPunishment(hwInfo.getMacAddress(), PunishmentAffect.HWID, PunishmentType.CHAT_BAN);
	}
	
	/**
	 * Starts a recurring task to manage the player's fame.<br>
	 * This method checks if the fame system is enabled and if the player meets the level requirements.<br>
	 * If valid, it schedules a {@code FameTask} using the provided delay and rate.
	 * @param delay The initial delay in milliseconds before the task starts.
	 * @param fameFixRate The rate at which the fame fix is applied.
	 */
	public void startFameTask(long delay, int fameFixRate)
	{
		if (!PlayerConfig.FAME_SYSTEM_ENABLED)
		{
			return;
		}
		
		if ((getLevel() < 40) || (getPlayerClass().level() < 2))
		{
			return;
		}
		
		if (_fameTask == null)
		{
			_fameTask = ThreadPool.scheduleAtFixedRate(new FameTask(this, fameFixRate), delay, delay);
		}
	}
	
	/**
	 * Stops the active fame task for this player.<br>
	 * This method cancels the {@code _fameTask} if it is currently running.<br>
	 * It then sets the {@code _fameTask} reference to {@code null}.
	 */
	public void stopFameTask()
	{
		if (_fameTask == null)
		{
			return;
		}
		
		_fameTask.cancel(false);
		_fameTask = null;
	}
	
	/**
	 * Starts the vitality task for this player.<br>
	 * This method checks if {@code PlayerConfig.ENABLE_VITALITY} is true.<br>
	 * It schedules a new {@code VitalityTask} to run every 60000 milliseconds.
	 */
	public void startVitalityTask()
	{
		if (PlayerConfig.ENABLE_VITALITY && (_vitalityTask == null))
		{
			_vitalityTask = ThreadPool.scheduleAtFixedRate(new VitalityTask(this), 1000, 60000);
		}
	}
	
	/**
	 * Stops the scheduled vitality task for this player.<br>
	 * This method cancels the {@code _vitalityTask} if it is currently running.<br>
	 * It then sets the {@code _vitalityTask} reference to {@code null}.
	 */
	public void stopVitalityTask()
	{
		if (_vitalityTask != null)
		{
			_vitalityTask.cancel(false);
			_vitalityTask = null;
		}
	}
	
	/**
	 * Retrieves the current power grade of the actor.
	 * @return the {@code int} value representing the power grade.
	 */
	public int getPowerGrade()
	{
		return _powerGrade;
	}
	
	/**
	 * Sets the current power grade for the actor.<br>
	 * This value determines the character's power level.
	 * @param power The new power grade to assign.
	 */
	public void setPowerGrade(int power)
	{
		_powerGrade = power;
	}
	
	/**
	 * Checks if the character has a cursed weapon equipped.<br>
	 * Returns {@code true} if a cursed weapon is currently active.<br>
	 * Returns {@code false} otherwise.
	 * @return {@code true} if a cursed weapon is equipped, {@code false} otherwise.
	 */
	public boolean isCursedWeaponEquipped()
	{
		return _cursedWeaponEquippedId != 0;
	}
	
	/**
	 * Sets the unique identifier for the currently equipped cursed weapon.<br>
	 * This updates the {@code _cursedWeaponEquippedId} field.
	 * @param value The ID of the cursed weapon to equip.
	 */
	public void setCursedWeaponEquippedId(int value)
	{
		_cursedWeaponEquippedId = value;
	}
	
	/**
	 * Retrieves the unique identifier of the currently equipped cursed weapon.
	 * @return The {@code int} ID of the cursed weapon.
	 */
	public int getCursedWeaponEquippedId()
	{
		return _cursedWeaponEquippedId;
	}
	
	/**
	 * Checks if a combat flag is currently equipped.
	 * @return {@code true} if the flag ID is not {@code null}, otherwise {@code false}.
	 */
	public boolean isCombatFlagEquipped()
	{
		return _combatFlagEquippedId;
	}
	
	/**
	 * Sets the ID of the equipped combat flag.<br>
	 * This updates the {@code _combatFlagEquippedId} field.
	 * @param value The unique identifier for the combat flag.
	 */
	public void setCombatFlagEquipped(boolean value)
	{
		_combatFlagEquippedId = value;
	}
	
	/**
	 * Retrieves the current number of charged souls.
	 * @return The total count of {@code _souls}.
	 */
	public int getChargedSouls()
	{
		return _souls;
	}
	
	/**
	 * Increases the current soul count of the player.<br>
	 * Sends a system message to notify the player of the change.<br>
	 * Restarts the soul task and updates the status packet.
	 * @param count The amount of souls to add.
	 */
	public void increaseSouls(int count)
	{
		_souls += count;
		final SystemMessage sm = new SystemMessage(SystemMessageId.YOUR_SOUL_COUNT_HAS_INCREASED_BY_S1_IT_IS_NOW_AT_S2);
		sm.addInt(count);
		sm.addInt(_souls);
		sendPacket(sm);
		restartSoulTask();
		sendPacket(new EtcStatusUpdate(this));
	}
	
	/**
	 * Reduces the current amount of souls by a specific value.<br>
	 * Ensures that the soul count does not drop below {@code 0}.<br>
	 * Updates the soul task status and sends a status update packet.
	 * @param count The number of souls to remove from the character.
	 * @return Always returns {@code true} after processing the reduction.
	 */
	public boolean decreaseSouls(int count)
	{
		_souls -= count;
		if (_souls < 0)
		{
			_souls = 0;
		}
		
		if (_souls == 0)
		{
			stopSoulTask();
		}
		else
		{
			restartSoulTask();
		}
		
		sendPacket(new EtcStatusUpdate(this));
		return true;
	}
	
	/**
	 * Resets the current soul count to {@code 0}.<br>
	 * Stops any active soul tasks.<br>
	 * Sends an {@code EtcStatusUpdate} packet to update the client.
	 */
	public void clearSouls()
	{
		_souls = 0;
		stopSoulTask();
		sendPacket(new EtcStatusUpdate(this));
	}
	
	/**
	 * Restarts the soul task for this entity.<br>
	 * It cancels any existing {@code _soulTask} if it is not {@code null}.<br>
	 * A new {@code ResetSoulsTask} is then scheduled to run after 600,000 milliseconds.
	 */
	private void restartSoulTask()
	{
		if (_soulTask != null)
		{
			_soulTask.cancel(false);
			_soulTask = null;
		}
		
		_soulTask = ThreadPool.schedule(new ResetSoulsTask(this), 600000);
	}
	
	/**
	 * Stops the active soul task for this entity.<br>
	 * This method cancels the {@code _soulTask} if it is not {@code null}.<br>
	 * It then sets the {@code _soulTask} reference to {@code null}.
	 */
	public void stopSoulTask()
	{
		if (_soulTask == null)
		{
			return;
		}
		
		_soulTask.cancel(false);
		_soulTask = null;
	}
	
	/**
	 * Retrieves the {@code DeathPenalty} of this player.
	 * @return the {@code DeathPenalty} of this player.
	 */
	public DeathPenalty getDeathPenalty()
	{
		return _deathPenalty;
	}
	
	/**
	 * Sends a damage message to the target creature.<br>
	 * This method handles notifications for misses, critical hits, and damage amounts.
	 * @param target The {@code Creature} receiving the damage.
	 * @param damage The amount of damage dealt.
	 * @param mcrit Set to {@code true} if the hit is a magic critical.
	 * @param pcrit Set to {@code true} if the hit is a physical critical.
	 * @param miss Set to {@code true} if the attack failed to hit the target.
	 */
	@Override
	public void sendDamageMessage(Creature target, int damage, boolean mcrit, boolean pcrit, boolean miss)
	{
		// Check if hit is missed.
		if (miss)
		{
			if (target.isPlayer())
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_HAS_EVADED_C2_S_ATTACK);
				sm.addPcName(target.asPlayer());
				sm.addString(getName());
				target.sendPacket(sm);
			}
			
			final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_ATTACK_WENT_ASTRAY);
			sm.addPcName(this);
			sendPacket(sm);
			return;
		}
		
		// Check if hit is critical.
		if (pcrit)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.C1_LANDED_A_CRITICAL_HIT);
			sm.addPcName(this);
			sendPacket(sm);
		}
		
		if (mcrit)
		{
			sendPacket(SystemMessageId.MAGIC_CRITICAL_HIT);
		}
		
		if (isInOlympiadMode() && target.isPlayer())
		{
			final Player player = target.asPlayer();
			if (player.isInOlympiadMode() && (player.getOlympiadGameId() == getOlympiadGameId()))
			{
				OlympiadGameManager.getInstance().notifyCompetitorDamage(this, damage);
			}
		}
		
		if (target.isInvul() && !target.isNpc())
		{
			sendPacket(SystemMessageId.THE_ATTACK_HAS_BEEN_BLOCKED);
		}
		else if (target.isDoor() || (target instanceof ControlTower))
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HIT_FOR_S1_DAMAGE);
			sm.addInt(damage);
			sendPacket(sm);
		}
		else if (this != target)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.C1_HAS_DONE_S3_POINTS_OF_DAMAGE_TO_C2);
			sm.addPcName(this);
			
			// Localisation related.
			String targetName = target.getName();
			if (MultilingualSupportConfig.MULTILANG_ENABLE && target.isNpc())
			{
				final String[] localisation = NpcNameLocalisationData.getInstance().getLocalisation(_lang, target.getId());
				if (localisation != null)
				{
					targetName = localisation[0];
				}
			}
			
			sm.addString(targetName);
			sm.addInt(damage);
			sendPacket(sm);
		}
	}
	
	/**
	 * Sets the unique identifier for the Agathion.<br>
	 * This value links the player to a specific NPC.
	 * @param npcId The {@code int} ID of the Agathion.
	 */
	public void setAgathionId(int npcId)
	{
		_agathionId = npcId;
	}
	
	/**
	 * Retrieves the unique identifier for the Agathion.
	 * @return the {@code int} ID of the Agathion.
	 */
	public int getAgathionId()
	{
		return _agathionId;
	}
	
	/**
	 * Retrieves the current vitality points for the actor.<br>
	 * This value is fetched from the {@code PlayerStat} object.
	 * @return The number of vitality points as an {@code int}.
	 */
	public int getVitalityPoints()
	{
		return getStat().getVitalityPoints();
	}
	
	/**
	 * Retrieves the current vitality level of the player.<br>
	 * This value is obtained from the {@code PlayerStat} object.
	 * @return The integer value representing the vitality level.
	 */
	public int getVitalityLevel()
	{
		return getStat().getVitalityLevel();
	}
	
	/**
	 * Updates the vitality points for the character.<br>
	 * This method modifies the underlying {@code PlayerStat} object.
	 * @param points The new amount of vitality points to set.
	 * @param quiet If {@code true}, the change will not trigger any notifications.
	 */
	public void setVitalityPoints(int points, boolean quiet)
	{
		getStat().setVitalityPoints(points, quiet);
	}
	
	/**
	 * Updates the vitality points for the character.<br>
	 * This method modifies the current vitality value based on the provided amount.
	 * @param points The amount of vitality to add or subtract.
	 * @param useRates Whether to apply specific rate multipliers to the points.
	 * @param quiet Whether to suppress any visual or system messages during the update.
	 */
	public void updateVitalityPoints(float points, boolean useRates, boolean quiet)
	{
		getStat().updateVitalityPoints(points, useRates, quiet);
	}
	
	/**
	 * Checks all paperdoll slots for valid equipment.<br>
	 * Unequips items that no longer meet their required conditions.<br>
	 * Sends a notification to the player if an item is removed.
	 */
	public void checkItemRestriction()
	{
		for (int i = 0; i < Inventory.PAPERDOLL_TOTALSLOTS; i++)
		{
			final Item equippedItem = _inventory.getPaperdollItem(i);
			if ((equippedItem != null) && !equippedItem.getTemplate().checkCondition(this, this, false))
			{
				_inventory.unEquipItemInSlot(i);
				
				final InventoryUpdate iu = new InventoryUpdate();
				iu.addModifiedItem(equippedItem);
				sendInventoryUpdate(iu);
				
				SystemMessage sm = null;
				if (equippedItem.getTemplate().getBodyPart() == BodyPart.BACK)
				{
					sendPacket(SystemMessageId.YOUR_CLOAK_HAS_BEEN_UNEQUIPPED_BECAUSE_YOUR_ARMOR_SET_IS_NO_LONGER_COMPLETE);
					return;
				}
				
				if (equippedItem.isEnchanted())
				{
					sm = new SystemMessage(SystemMessageId.THE_EQUIPMENT_S1_S2_HAS_BEEN_REMOVED);
					sm.addInt(equippedItem.getEnchantLevel());
				}
				else
				{
					sm = new SystemMessage(SystemMessageId.S1_HAS_BEEN_DISARMED);
				}
				
				sm.addItemName(equippedItem);
				sendPacket(sm);
			}
		}
	}
	
	/**
	 * Adds a new {@code Skill} to the actor's transformation skills.<br>
	 * If the skill is passive, it also registers it as an active skill.
	 * @param sk The {@code Skill} object to be added.
	 */
	public void addTransformSkill(Skill sk)
	{
		_transformSkills.put(sk.getId(), sk);
		if (sk.isPassive())
		{
			addSkill(sk, false);
		}
	}
	
	/**
	 * Retrieves a specific transformation skill based on its unique identifier.<br>
	 * This method looks up the skill in the internal collection.
	 * @param id The unique identifier of the transformation skill.
	 * @return The {@code Skill} object associated with the provided ID, or {@code null} if not found.
	 */
	public Skill getTransformSkill(int id)
	{
		return _transformSkills.get(id);
	}
	
	/**
	 * Checks if the player possesses a specific transform skill.<br>
	 * This method looks up the provided {@code id} in the internal skills map.
	 * @param id The unique identifier of the transform skill to check.
	 * @return {@code true} if the skill exists, {@code false} otherwise.
	 */
	public boolean hasTransformSkill(int id)
	{
		return _transformSkills.containsKey(id);
	}
	
	/**
	 * Removes all active transform skills from the actor.<br>
	 * This method clears the {@code _transformSkills} collection.
	 */
	public void removeAllTransformSkills()
	{
		_transformSkills.clear();
	}
	
	/**
	 * Starts the feeding process for a pet or mount.<br>
	 * This method checks if the actor is mounted and has a valid target.<br>
	 * It initializes the feed gauge and schedules a periodic task to consume food.
	 * @param npcId The unique identifier of the NPC to be fed.
	 */
	protected void startFeed(int npcId)
	{
		_canFeed = npcId > 0;
		if (!isMounted())
		{
			return;
		}
		
		if (hasSummon())
		{
			setCurrentFeed(_summon.asPet().getCurrentFed());
			_controlItemId = _summon.getControlObjectId();
			final int feedConsume = getFeedConsume();
			sendPacket(new SetupGauge(getObjectId(), 3, (_curFeed * 10000) / feedConsume, (getMaxFeed() * 10000) / feedConsume));
			if (!isDead())
			{
				_mountFeedTask = ThreadPool.scheduleAtFixedRate(new PetFeedTask(this), 10000, 10000);
			}
		}
		else if (_canFeed)
		{
			setCurrentFeed(getMaxFeed());
			final int feedConsume = getFeedConsume();
			sendPacket(new SetupGauge(getObjectId(), 3, (_curFeed * 10000) / feedConsume, (getMaxFeed() * 10000) / feedConsume));
			if (!isDead())
			{
				_mountFeedTask = ThreadPool.scheduleAtFixedRate(new PetFeedTask(this), 10000, 10000);
			}
		}
	}
	
	/**
	 * Stops the active mount feed task.<br>
	 * This method cancels the {@code _mountFeedTask} if it is currently running.<br>
	 * It then sets the task reference to {@code null}.
	 */
	public void stopFeed()
	{
		if (_mountFeedTask == null)
		{
			return;
		}
		
		_mountFeedTask.cancel(false);
		_mountFeedTask = null;
	}
	
	/**
	 * Retrieves the level data for a specific pet.<br>
	 * This method fetches data from {@code PetData} if it is not already cached.
	 * @param npcId The unique identifier of the NPC.
	 * @return The {@code PetLevelData} associated with the given ID.
	 */
	private PetLevelData getPetLevelData(int npcId)
	{
		if (_leveldata == null)
		{
			_leveldata = PetData.getInstance().getPetData(npcId).getPetLevelData(getMountLevel());
		}
		
		return _leveldata;
	}
	
	/**
	 * Retrieves the current feed value.
	 * @return The current {@code int} value of the feed.
	 */
	public int getCurrentFeed()
	{
		return _curFeed;
	}
	
	/**
	 * Retrieves the current feed consumption rate for the pet.<br>
	 * It checks if the pet is currently attacking to determine the correct value.<br>
	 * If attacking, it returns the battle feed rate.<br>
	 * Otherwise, it returns the normal feed rate.
	 * @return The integer value of the required feed consumption.
	 */
	public int getFeedConsume()
	{
		// Fighting while riding uses the battle food rate.
		if (isInCombat())
		{
			return getPetLevelData(_mountNpcId).getPetFeedBattleOnRide();
		}
		
		return getPetLevelData(_mountNpcId).getPetFeedNormalOnRide();
	}
	
	/**
	 * Sets the current feed level for the actor.<br>
	 * This method updates the {@code _curFeed} value based on the provided amount.<br>
	 * It also sends a packet to update the gauge and broadcasts info if the hunger state changes.
	 * @param num The new feed amount to set.
	 */
	public void setCurrentFeed(int num)
	{
		final boolean lastHungryState = isHungry();
		final int maxFeed = getMaxFeed();
		_curFeed = num > maxFeed ? maxFeed : num;
		
		final int feedConsume = getFeedConsume();
		sendPacket(new SetupGauge(getObjectId(), 3, (_curFeed * 10000) / feedConsume, (maxFeed * 10000) / feedConsume));
		
		// Broadcast move speed change when strider becomes hungry / full.
		if (lastHungryState != isHungry())
		{
			broadcastUserInfo();
		}
	}
	
	/**
	 * Retrieves the maximum feed amount for the current mount.<br>
	 * This value is fetched from the pet data associated with the mount NPC ID.
	 * @return the maximum feed value as an {@code int}
	 */
	private int getMaxFeed()
	{
		return getPetLevelData(_mountNpcId).getPetMaxFeed();
	}
	
	/**
	 * Checks if the current pet is hungry.<br>
	 * This method evaluates the pet's feed level against its maximum capacity.<br>
	 * It also verifies that the pet exists and can be fed.
	 * @return {@code true} if the pet is hungry, {@code false} otherwise.
	 */
	public boolean isHungry()
	{
		return _canFeed && (getCurrentFeed() < ((PetData.getInstance().getPetData(getMountNpcId()).getHungryLimit() / 100f) * getPetLevelData(getMountNpcId()).getPetMaxFeed()));
	}
	
	/**
	 * Schedules a task to dismount the player after a specific time.<br>
	 * The delay is converted from seconds to milliseconds.
	 * @param delay The number of seconds to wait before dismounting.
	 */
	public void enteredNoLanding(int delay)
	{
		_dismountTask = ThreadPool.schedule(new DismountTask(this), delay * 1000);
	}
	
	/**
	 * Cancels the active dismount task if one exists.<br>
	 * Sets the {@code _dismountTask} reference to {@code null}.
	 */
	public void exitedNoLanding()
	{
		if (_dismountTask == null)
		{
			return;
		}
		
		_dismountTask.cancel(true);
		_dismountTask = null;
	}
	
	/**
	 * Saves the current feeding status of a pet to the database.<br>
	 * This method updates the {@code fed} column for a specific item object ID.<br>
	 * It resets the internal {@code _controlItemId} to {@code 0} after a successful update.
	 * @param petId The unique identifier of the pet being updated.
	 */
	public void storePetFood(int petId)
	{
		if ((_controlItemId == 0) || (petId == 0))
		{
			return;
		}
		
		final String req = "UPDATE pets SET fed=? WHERE item_obj_id = ?";
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(req))
		{
			ps.setInt(1, _curFeed);
			ps.setInt(2, _controlItemId);
			ps.executeUpdate();
			_controlItemId = 0;
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed to store Pet [NpcId: " + petId + "] data", e);
		}
	}
	
	/**
	 * Sets whether the player is currently in a siege. <br>
	 * This updates the {@code _isInSiege} status flag.
	 * @param value The new siege status to set.
	 */
	public void setInSiege(boolean value)
	{
		_isInSiege = value;
	}
	
	/**
	 * Checks if the player is currently in a siege state.
	 * @return {@code true} if the player is in a siege, {@code false} otherwise.
	 */
	public boolean isInSiege()
	{
		return _isInSiege;
	}
	
	/**
	 * Updates the status of whether the character is currently in a hideout siege.<br>
	 * This method sets the {@code _isInHideoutSiege} flag to either {@code true} or {@code false}.
	 * @param isInHideoutSiege The new siege status to apply.
	 */
	public void setInHideoutSiege(boolean isInHideoutSiege)
	{
		_isInHideoutSiege = isInHideoutSiege;
	}
	
	/**
	 * Checks if the player is currently participating in a hideout siege.
	 * @return {@code true} if the player is in a hideout siege, {@code false} otherwise.
	 */
	public boolean isInHideoutSiege()
	{
		return _isInHideoutSiege;
	}
	
	/**
	 * Checks if the character is currently riding a flying mount.<br>
	 * This method returns {@code true} if the transformation exists and is in flight.<br>
	 * It returns {@code false} otherwise.
	 * @return {@code true} if the character is on a flying mount, {@code false} otherwise.
	 */
	public boolean isFlyingMounted()
	{
		return isTransformed() && getTransformation().isFlying();
	}
	
	/**
	 * Sets whether the player is currently in free look mode.<br>
	 * This determines if the camera can be rotated independently of character movement.
	 * @param value The {@code boolean} state to set for free look.
	 */
	public void setFreeLook(boolean value)
	{
		_freeLook = value;
	}
	
	/**
	 * Checks if the player is currently using free look mode.
	 * @return {@code true} if free look is active, {@code false} otherwise.
	 */
	public boolean isFreeLook()
	{
		return _freeLook;
	}
	
	/**
	 * Retrieves the current number of charges.
	 * @return the total count of {@code charges}
	 */
	public int getCharges()
	{
		return _charges.get();
	}
	
	/**
	 * Increases the current force charges of the player.<br>
	 * Checks if the new total exceeds the maximum allowed limit.<br>
	 * Resets the charge clear task whenever a charge is added.
	 * @param count The number of charges to add.
	 * @param max The maximum capacity for charges.
	 */
	public void increaseCharges(int count, int max)
	{
		if (_charges.get() >= max)
		{
			sendPacket(SystemMessageId.YOUR_FORCE_HAS_REACHED_MAXIMUM_CAPACITY);
			return;
		}
		
		// Charge clear task should be reset every time a charge is increased.
		restartChargeTask();
		
		if (_charges.addAndGet(count) >= max)
		{
			_charges.set(max);
			sendPacket(SystemMessageId.YOUR_FORCE_HAS_REACHED_MAXIMUM_CAPACITY);
		}
		else
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOUR_FORCE_HAS_INCREASED_TO_LEVEL_S1);
			sm.addInt(_charges.get());
			sendPacket(sm);
		}
		
		sendPacket(new EtcStatusUpdate(this));
	}
	
	/**
	 * Reduces the current number of charges by a specific amount.<br>
	 * This method checks if enough charges are available before proceeding.<br>
	 * It updates the charge task status and sends a status update packet.
	 * @param count The number of charges to remove.
	 * @return {@code true} if the charges were successfully decreased, {@code false} otherwise.
	 */
	public boolean decreaseCharges(int count)
	{
		if (_charges.get() < count)
		{
			return false;
		}
		
		// Charge clear task should be reset every time a charge is decreased and stopped when charges become 0.
		if (_charges.addAndGet(-count) == 0)
		{
			stopChargeTask();
		}
		else
		{
			restartChargeTask();
		}
		
		sendPacket(new EtcStatusUpdate(this));
		return true;
	}
	
	/**
	 * Resets the current charges to {@code 0}.<br>
	 * Sends an {@code EtcStatusUpdate} packet to update the client.
	 */
	public void clearCharges()
	{
		_charges.set(0);
		sendPacket(new EtcStatusUpdate(this));
	}
	
	/**
	 * Cancels the existing charge task if it is currently running.<br>
	 * Schedules a new {@code ResetChargesTask} to run after 600000 milliseconds.
	 */
	private void restartChargeTask()
	{
		if (_chargeTask != null)
		{
			synchronized (this)
			{
				_chargeTask.cancel(false);
			}
		}
		
		_chargeTask = ThreadPool.schedule(new ResetChargesTask(this), 600000);
	}
	
	/**
	 * Stops the active charge task for this actor.<br>
	 * It cancels the {@code _chargeTask} if it is not {@code null}.<br>
	 * The {@code _chargeTask} reference is then set to {@code null}.
	 */
	public void stopChargeTask()
	{
		if (_chargeTask == null)
		{
			return;
		}
		
		_chargeTask.cancel(false);
		_chargeTask = null;
	}
	
	/**
	 * Retrieves the teleport bookmarks of this player.
	 * @return the {@code TeleportBookmarkList} of this player.
	 */
	public TeleportBookmarkList getTeleportBookmarkList()
	{
		return _teleportBookmarks;
	}
	
	/**
	 * Sends updated information about this entity to a specific {@code Player}.<br>
	 * This method updates the player's view of the entity's position and visibility.<br>
	 * It also synchronizes relationship data for both entities and their summons.<br>
	 * Finally, it sends relevant packets based on the current private store type.
	 * @param player The {@code Player} receiving the information.
	 */
	@Override
	public void sendInfo(Player player)
	{
		final boolean invisToTarget = isInvisible() && player.isGM();
		if (isInBoat())
		{
			setXYZ(getBoat().getLocation());
			player.sendPacket(new CharInfo(this, invisToTarget));
			player.sendPacket(new ExBrExtraUserInfo(this));
			player.sendPacket(new GetOnVehicle(getObjectId(), getBoat().getObjectId(), _inVehiclePosition));
		}
		else if (isInAirShip())
		{
			setXYZ(getAirShip().getLocation());
			player.sendPacket(new CharInfo(this, invisToTarget));
			player.sendPacket(new ExBrExtraUserInfo(this));
			player.sendPacket(new ExGetOnAirShip(this, getAirShip()));
		}
		else
		{
			player.sendPacket(new CharInfo(this, invisToTarget));
			player.sendPacket(new ExBrExtraUserInfo(this));
		}
		
		// Show a late arrival the player seated on the throne.
		if ((_throneId > 0) && _waitTypeSitting)
		{
			player.sendPacket(new ChairSit(this, _throneId));
		}
		
		final int relation = getRelation(player);
		final boolean isAutoAttackable = isAutoAttackable(player);
		final int objectId = player.getObjectId();
		final RelationCache cache = getKnownRelations().get(objectId);
		if ((cache == null) || (cache.getRelation() != relation) || (cache.isAutoAttackable() != isAutoAttackable))
		{
			player.sendPacket(new RelationChanged(this, relation, isAutoAttackable));
			if (hasSummon())
			{
				player.sendPacket(new RelationChanged(_summon, relation, isAutoAttackable));
			}
			
			getKnownRelations().put(objectId, new RelationCache(relation, isAutoAttackable));
		}
		
		switch (_privateStoreType)
		{
			case SELL:
			{
				player.sendPacket(new PrivateStoreMsgSell(this));
				break;
			}
			case PACKAGE_SELL:
			{
				player.sendPacket(new ExPrivateStoreSetWholeMsg(this));
				break;
			}
			case BUY:
			{
				player.sendPacket(new PrivateStoreMsgBuy(this));
				break;
			}
			case MANUFACTURE:
			{
				player.sendPacket(new RecipeShopMsg(this));
				break;
			}
		}
		
		// Required for showing mount transformations to players that just entered the game.
		if (isTransformed())
		{
			player.sendPacket(new CharInfo(this, invisToTarget));
		}
	}
	
	/**
	 * Starts playing a movie for the character.<br>
	 * This method stops current movement and attacks before starting the scene.<br>
	 * It ensures that the movie only starts if one is not already active.
	 * @param holder The {@code MovieHolder} containing the movie data to be played.
	 */
	public void playMovie(MovieHolder holder)
	{
		if (_movieHolder != null)
		{
			return;
		}
		
		abortAttack();
		
		// abortCast(); Confirmed in retail, playing a movie does not abort cast.
		stopMove(null);
		setMovieHolder(holder);
		if (!isTeleporting())
		{
			sendPacket(new ExStartScenePlayer(holder.getMovie()));
		}
	}
	
	/**
	 * Stops the currently playing movie for the player.<br>
	 * This method sends a stop packet and clears the {@code movieHolder}.
	 */
	public void stopMovie()
	{
		setMovieHolder(null);
	}
	
	/**
	 * Checks if the character is allowed to enchant skills.<br>
	 * This method verifies several conditions such as transformation status and current actions.<br>
	 * It returns {@code false} if the character is locked, transformed, casting, or in a vehicle.
	 * @return {@code true} if all conditions are met; {@code false} otherwise.
	 */
	public boolean isAllowedToEnchantSkills()
	{
		if (_subclassLock)
		{
			return false;
		}
		
		if (isTransformed() || isInStance())
		{
			return false;
		}
		
		if (AttackStanceTaskManager.getInstance().hasAttackStanceTask(this))
		{
			return false;
		}
		
		if (isCastingNow())
		{
			return false;
		}
		
		if (isInBoat() || isInAirShip())
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Sets the creation date for the actor.<br>
	 * This method updates the {@code _createDate} field with the provided value.
	 * @param createDate The {@code Calendar} object representing the date of creation.
	 */
	public void setCreateDate(Calendar createDate)
	{
		_createDate = createDate;
	}
	
	/**
	 * Retrieves the date when this object was created.
	 * @return the {@code Calendar} object representing the creation date.
	 */
	public Calendar getCreateDate()
	{
		return _createDate;
	}
	
	/**
	 * Checks if today is the character's birthday.<br>
	 * It handles leap year logic for characters created on February 29.<br>
	 * Returns a value based on how many days away the next birthday is.
	 * @return The number of days until the next birthday, or 0 if it is today, or -1 if no match is found.
	 */
	public int checkBirthDay()
	{
		final Calendar now = Calendar.getInstance();
		
		// "Characters with a February 29 creation date will receive a gift on February 28."
		if ((_createDate.get(Calendar.DAY_OF_MONTH) == 29) && (_createDate.get(Calendar.MONTH) == 1))
		{
			_createDate.add(Calendar.HOUR_OF_DAY, -24);
		}
		
		if ((now.get(Calendar.MONTH) == _createDate.get(Calendar.MONTH)) && (now.get(Calendar.DAY_OF_MONTH) == _createDate.get(Calendar.DAY_OF_MONTH)) && (now.get(Calendar.YEAR) != _createDate.get(Calendar.YEAR)))
		{
			return 0;
		}
		
		int i;
		for (i = 1; i < 6; i++)
		{
			now.add(Calendar.HOUR_OF_DAY, 24);
			if ((now.get(Calendar.MONTH) == _createDate.get(Calendar.MONTH)) && (now.get(Calendar.DAY_OF_MONTH) == _createDate.get(Calendar.DAY_OF_MONTH)) && (now.get(Calendar.YEAR) != _createDate.get(Calendar.YEAR)))
			{
				return i;
			}
		}
		
		return -1;
	}
	
	/** Friend list. */
	private final Friends _friends = new Friends(this);
	
	/**
	 * Retrieves the {@code Friends} of this player.
	 * @return the {@code Friends} of this player.
	 */
	public Friends getFriends()
	{
		return _friends;
	}
	
	/**
	 * Checks if the silence mode is currently active.
	 * @return {@code true} if silence mode is enabled, {@code false} otherwise.
	 */
	public boolean isSilenceMode()
	{
		return _silenceMode;
	}
	
	/**
	 * Checks if the player is currently affected by silence mode.<br>
	 * This method accounts for specific exclusions defined in the configuration.
	 * @param playerObjId The unique identifier of the player to check.
	 * @return {@code true} if the player is silenced, {@code false} otherwise.
	 */
	public boolean isSilenceMode(int playerObjId)
	{
		if (PlayerConfig.SILENCE_MODE_EXCLUDE && _silenceMode && (_silenceModeExcluded != null))
		{
			return !_silenceModeExcluded.contains(playerObjId);
		}
		
		return _silenceMode;
	}
	
	/**
	 * Enables or disables silence mode for the actor.<br>
	 * This method also clears any exceptions from the silence mode.<br>
	 * It sends a status update packet to the client.
	 * @param mode The boolean value to set for silence mode.
	 */
	public void setSilenceMode(boolean mode)
	{
		_silenceMode = mode;
		if (_silenceModeExcluded != null)
		{
			_silenceModeExcluded.clear(); // Clear the excluded list on each setSilenceMode.
		}
		
		sendPacket(new EtcStatusUpdate(this));
	}
	
	/**
	 * Adds a player to the list of entities excluded from silence mode.<br>
	 * This ensures that the specified player will not be affected by silence mechanics.
	 * @param playerObjId The unique identifier of the player to exclude.
	 */
	public void addSilenceModeExcluded(int playerObjId)
	{
		if (_silenceModeExcluded == null)
		{
			_silenceModeExcluded = new ArrayList<>(1);
		}
		
		_silenceModeExcluded.add(playerObjId);
	}
	
	/**
	 * Gets the collision radius of the actor.<br>
	 * This value is used to determine the physical size for hit detection.<br>
	 * It accounts for mounts, transformations, and gender-specific templates.
	 * @return The calculated collision radius as a {@code float}.
	 */
	@Override
	public float getCollisionRadius()
	{
		if (isMounted() && (_mountNpcId > 0))
		{
			return NpcData.getInstance().getTemplate(getMountNpcId()).getFCollisionRadius();
		}
		
		final float defaultCollisionRadius = _appearance.isFemale() ? getBaseTemplate().getFCollisionRadiusFemale() : getBaseTemplate().getFCollisionRadius();
		final Transform transform = getTransformation();
		if (transform == null)
		{
			return defaultCollisionRadius;
		}
		
		return transform.getCollisionRadius(this, defaultCollisionRadius);
	}
	
	/**
	 * Retrieves the collision height of the actor.<br>
	 * This value is used to determine how high an entity occupies in the world.<br>
	 * It accounts for mounts, transformations, and gender-specific templates.
	 * @return The calculated collision height as a {@code float}.
	 */
	@Override
	public float getCollisionHeight()
	{
		if (isMounted() && (_mountNpcId > 0))
		{
			return NpcData.getInstance().getTemplate(getMountNpcId()).getFCollisionHeight();
		}
		
		final float defaultCollisionHeight = _appearance.isFemale() ? getBaseTemplate().getFCollisionHeightFemale() : getBaseTemplate().getFCollisionHeight();
		final Transform transform = getTransformation();
		if (transform == null)
		{
			return defaultCollisionHeight;
		}
		
		return transform.getCollisionHeight(this, defaultCollisionHeight);
	}
	
	/**
	 * Retrieves the current X coordinate of the client.
	 * @return the {@code int} value representing the X position.
	 */
	public int getClientX()
	{
		return _clientX;
	}
	
	/**
	 * Retrieves the current Y coordinate of the client.
	 * @return the {@code int} value representing the Y position.
	 */
	public int getClientY()
	{
		return _clientY;
	}
	
	/**
	 * Retrieves the current Z coordinate of the client.
	 * @return the {@code int} value representing the Z position.
	 */
	public int getClientZ()
	{
		return _clientZ;
	}
	
	/**
	 * Retrieves the current heading of the client.
	 * @return The integer value representing the client's heading.
	 */
	public int getClientHeading()
	{
		return _clientHeading;
	}
	
	/**
	 * Sets the client X coordinate for the player.<br>
	 * This updates the internal {@code _clientX} field.
	 * @param value The new X coordinate to set.
	 */
	public void setClientX(int value)
	{
		_clientX = value;
	}
	
	/**
	 * Sets the client Y coordinate for the player.<br>
	 * This updates the internal {@code _clientY} field.
	 * @param value The new Y coordinate to set.
	 */
	public void setClientY(int value)
	{
		_clientY = value;
	}
	
	/**
	 * Sets the Z coordinate of the client.<br>
	 * This updates the vertical position in the game world.
	 * @param value The new {@code int} value for the Z coordinate.
	 */
	public void setClientZ(int value)
	{
		_clientZ = value;
	}
	
	/**
	 * Sets the current heading for the client.<br>
	 * This updates the {@code _clientHeading} field with a new value.
	 * @param value The new heading value to set.
	 */
	public void setClientHeading(int value)
	{
		_clientHeading = value;
	}
	
	/**
	 * Retail: a fall past the safe fall height deals ((height - safe fall) / 10)^2.
	 * @param height The height fallen in one move step.
	 */
	public void fall(int height)
	{
		final int safeFallHeight = getBaseTemplate().getSafeFallHeight();
		if (height <= safeFallHeight)
		{
			return;
		}
		
		final int damage = (int) Formulas.calcFallDam(this, height - safeFallHeight);
		if ((damage > 0) && !isHpBlocked())
		{
			reduceCurrentHp(Math.min(damage, getCurrentHp() - 1), null, false, true, null);
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_RECEIVED_S1_FALLING_DAMAGE);
			sm.addInt(damage);
			sendPacket(sm);
		}
	}
	
	/**
	 * Retrieves the current movie holder instance.
	 * @return the {@code MovieHolder} object.
	 */
	public MovieHolder getMovieHolder()
	{
		return _movieHolder;
	}
	
	/**
	 * Sets the {@code MovieHolder} for this actor.<br>
	 * This method updates the internal reference to a {@code MovieHolder} object.
	 * @param movie The {@code MovieHolder} to be assigned.
	 */
	public void setMovieHolder(MovieHolder movie)
	{
		_movieHolder = movie;
	}
	
	/**
	 * Updates the timestamp for the last item auction request.<br>
	 * This method sets {@code _lastItemAuctionInfoRequest} to the current system time.
	 */
	public void updateLastItemAuctionRequest()
	{
		_lastItemAuctionInfoRequest = System.currentTimeMillis();
	}
	
	/**
	 * Checks if the item auction polling is currently active.<br>
	 * It returns {@code true} if less than 2000 milliseconds have passed since the last request.<br>
	 * This prevents the system from requesting auction data too frequently.
	 * @return {@code true} if the poll is still active, {@code false} otherwise.
	 */
	public boolean isItemAuctionPolling()
	{
		return (System.currentTimeMillis() - _lastItemAuctionInfoRequest) < 2000;
	}
	
	/**
	 * Checks if the character is currently unable to move.<br>
	 * This returns {@code true} if movement is restricted by a status, a movie, or fishing.
	 * @return {@code true} if movement is disabled, {@code false} otherwise.
	 */
	@Override
	public boolean isMovementDisabled()
	{
		return super.isMovementDisabled() || (_movieHolder != null);
	}
	
	/**
	 * Retrieves the HTML prefix for the current actor.<br>
	 * This method returns an empty {@code String} if multilingual support is disabled.
	 * @return The HTML prefix string.
	 */
	public String getHtmlPrefix()
	{
		return MultilingualSupportConfig.MULTILANG_ENABLE ? _htmlPrefix : "";
	}
	
	/**
	 * Retrieves the current language of the actor.
	 * @return The language code as a {@code String}.
	 */
	public String getLang()
	{
		return _lang;
	}
	
	/**
	 * Sets the language for the actor.<br>
	 * This method checks if multilingual support is enabled and allowed.<br>
	 * It updates the internal language and HTML prefix accordingly.
	 * @param lang The language code to set.
	 * @return {@code true} if the requested language was successfully set, otherwise {@code false}.
	 */
	public boolean setLang(String lang)
	{
		boolean result = false;
		if (MultilingualSupportConfig.MULTILANG_ENABLE)
		{
			if (MultilingualSupportConfig.MULTILANG_ALLOWED.contains(lang))
			{
				_lang = lang;
				result = true;
			}
			else
			{
				_lang = MultilingualSupportConfig.MULTILANG_DEFAULT;
			}
			
			_htmlPrefix = _lang.equals("en") ? "" : "data/lang/" + _lang + "/";
		}
		else
		{
			_lang = null;
			_htmlPrefix = "";
		}
		
		return result;
	}
	
	/**
	 * Retrieves the current amount of PC Cafe points.
	 * @return The number of {@code pcCafePoints} owned by the player.
	 */
	public int getPcCafePoints()
	{
		return _pcCafePoints;
	}
	
	/**
	 * Updates the current PC Cafe points for the player.<br>
	 * This method ensures the value does not exceed {@code PremiumSystemConfig.PC_CAFE_MAX_POINTS}.
	 * @param count The number of points to set.
	 */
	public void setPcCafePoints(int count)
	{
		_pcCafePoints = count < PremiumSystemConfig.PC_CAFE_MAX_POINTS ? count : PremiumSystemConfig.PC_CAFE_MAX_POINTS;
	}
	
	/**
	 * Removes the player from all active boss zones.<br>
	 * This method iterates through every zone in {@code GrandBossManager}.<br>
	 * It calls {@code removePlayer(this)} on each zone to update the status.
	 */
	public void removeFromBossZone()
	{
		try
		{
			for (BossZone zone : GrandBossManager.getInstance().getZones().values())
			{
				zone.removePlayer(this);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception on removeFromBossZone(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Validates the current skill levels of the player.<br>
	 * This method checks if any skills exceed the allowed limits defined in {@code SkillTreeData}.<br>
	 * If a skill is too high, it calls {@code deacreaseSkillLevel} to lower it.
	 */
	public void checkPlayerSkills()
	{
		for (Entry<Integer, Skill> e : getSkills().entrySet())
		{
			final Integer skillKey = e.getKey();
			final Skill skillValue = e.getValue();
			final SkillLearn learn = SkillTreeData.getInstance().getClassSkill(skillKey, skillValue.getLevel() % 100, getPlayerClass());
			if (learn != null)
			{
				final int levelDiff = skillKey == CommonSkill.EXPERTISE.getId() ? 0 : 9;
				if (getLevel() < (learn.getGetLevel() - levelDiff))
				{
					deacreaseSkillLevel(skillValue, levelDiff);
				}
			}
		}
	}
	
	/**
	 * Reduces the level of a specific skill.<br>
	 * This method finds the next lowest valid skill level based on the player's current level.<br>
	 * If no lower level is available, the skill is removed from the character.
	 * @param skill The {@code Skill} object to be modified.
	 * @param levelDiff The amount of levels to subtract from the requirement check.
	 */
	private void deacreaseSkillLevel(Skill skill, int levelDiff)
	{
		int nextLevel = -1;
		final Map<Integer, SkillLearn> skillTree = SkillTreeData.getInstance().getCompleteClassSkillTree(getPlayerClass());
		for (SkillLearn sl : skillTree.values())
		{
			final int slSkillLevel = sl.getSkillLevel();
			if ((sl.getSkillId() == skill.getId()) && (nextLevel < slSkillLevel) && (getLevel() >= (sl.getGetLevel() - levelDiff)))
			{
				nextLevel = slSkillLevel; // next possible skill level
			}
		}
		
		if (nextLevel == -1)
		{
			LOGGER.info("Removing skill " + skill + " from " + this);
			removeSkill(skill, true); // there is no lower skill
		}
		else
		{
			LOGGER.info("Decreasing skill " + skill + " to " + nextLevel + " for " + this);
			addSkill(SkillData.getInstance().getSkill(skill.getId(), nextLevel), true); // replace with lower one
		}
	}
	
	/**
	 * Checks if the actor is currently able to perform a social action.<br>
	 * This method verifies that the actor is not busy, alive, or restricted by status effects.<br>
	 * It also ensures the actor's AI intention is set to {@code IDLE}.
	 * @return {@code true} if all conditions for a social action are met; {@code false} otherwise.
	 */
	public boolean canMakeSocialAction()
	{
		return (_privateStoreType == PrivateStoreType.NONE) && (getActiveRequester() == null) && !isAlikeDead() && !isAllSkillsDisabled() && !isCastingNow() && (getAI().getIntention() == Intention.IDLE);
	}
	
	/**
	 * Sets the multi-social action and its corresponding target.<br>
	 * This method updates the internal state for social interactions.
	 * @param id The unique identifier for the social action.
	 * @param targetId The unique identifier for the target of the action.
	 */
	public void setMultiSocialAction(int id, int targetId)
	{
		_multiSociaAction = id;
		_multiSocialTarget = targetId;
	}
	
	/**
	 * Retrieves the current multi-social action value.
	 * @return The integer value of {@code _multiSociaAction}.
	 */
	public int getMultiSociaAction()
	{
		return _multiSociaAction;
	}
	
	/**
	 * Retrieves the current multi-social target value.
	 * @return The integer value of {@code _multiSocialTarget}.
	 */
	public int getMultiSocialTarget()
	{
		return _multiSocialTarget;
	}
	
	/**
	 * Retrieves the current bookmark slot index.
	 * @return The integer value of the {@code _bookmarkSlot}.
	 */
	public int getBookmarkSlot()
	{
		return _bookmarkSlot;
	}
	
	/**
	 * Sets the current bookmark slot for the player.<br>
	 * This method updates the internal state and sends a packet to the client.
	 * @param slot The index of the bookmark slot to set.
	 */
	public void setBookmarkSlot(int slot)
	{
		_bookmarkSlot = slot;
		sendPacket(new ExGetBookMarkInfoPacket(this));
	}
	
	/**
	 * Retrieves the maximum number of quest items allowed in an inventory.<br>
	 * This value is pulled from the {@code PlayerConfig} class.
	 * @return the maximum limit for quest items as an {@code int}.
	 */
	public int getQuestInventoryLimit()
	{
		return PlayerConfig.INVENTORY_MAXIMUM_QUEST_ITEMS;
	}
	
	/**
	 * Checks if the current actor is allowed to attack a specific {@code Creature}.<br>
	 * This method evaluates various conditions such as target attackability, zone types, and party status.<br>
	 * It also considers clan relations, duel states, and PvP flags to determine eligibility.
	 * @param creature The {@code Creature} that is being checked for a valid attack.
	 * @return {@code true} if the attack is permitted, otherwise {@code false}.
	 */
	public boolean canAttackCreature(Creature creature)
	{
		if (creature == null)
		{
			return false;
		}
		
		if (creature.isAttackable())
		{
			return true;
		}
		
		if (creature.isPlayable())
		{
			if (creature.isInsideZone(ZoneId.PVP) && !creature.isInsideZone(ZoneId.SIEGE))
			{
				return true;
			}
			
			Player target;
			if (creature.isSummon())
			{
				target = creature.asSummon().getOwner();
			}
			else
			{
				target = creature.asPlayer();
			}
			
			if (isInDuel() && target.isInDuel() && (target.getDuelId() == getDuelId()))
			{
				return true;
			}
			else if (isInParty() && target.isInParty())
			{
				final Party selfParty = getParty();
				final Party targetParty = target.getParty();
				if (selfParty == targetParty)
				{
					return false;
				}
				
				final CommandChannel selfChannel = selfParty.getCommandChannel();
				final CommandChannel targetChannel = targetParty.getCommandChannel();
				if (((selfChannel != null) || (targetChannel != null)) && (selfChannel == targetChannel))
				{
					return false;
				}
			}
			else if ((getClan() != null) && (target.getClan() != null))
			{
				if (getClanId() == target.getClanId())
				{
					return false;
				}
				
				final int myAllyId = getAllyId();
				if (((myAllyId > 0) || (target.getAllyId() > 0)) && (myAllyId == target.getAllyId()))
				{
					return false;
				}
				
				final Clan selfClan = getClan();
				final Clan targetClan = target.getClan();
				if (selfClan.isAtWarWith(targetClan.getId()) && targetClan.isAtWarWith(selfClan.getId()))
				{
					return true;
				}
			}
			else if ((getClan() == null) || (target.getClan() == null))
			{
				if ((target.getPvpFlag() == 0) && (target.getKarma() == 0))
				{
					return false;
				}
			}
		}
		
		return true;
	}
	
	/**
	 * Checks if the inventory is nearly full.<br>
	 * It returns {@code true} if the current size is less than or equal to 90% of the limit.
	 * @param includeQuestInv Determines whether to count quest items in the total size.
	 * @return {@code true} if the inventory is under 90% capacity, {@code false} otherwise.
	 */
	public boolean isInventoryUnder90(boolean includeQuestInv)
	{
		return (includeQuestInv ? _inventory.getSize() : _inventory.getNonQuestSize()) <= (getInventoryLimit() * 0.9);
	}
	
	/**
	 * Checks if the current inventory is less than 80% full.<br>
	 * This method calculates the capacity based on the {@code includeQuestInv} flag.
	 * @param includeQuestInv Determines whether to count quest items in the size calculation.
	 * @return {@code true} if the inventory is under 80% capacity, {@code false} otherwise.
	 */
	public boolean isInventoryUnder80(boolean includeQuestInv)
	{
		return (includeQuestInv ? _inventory.getSize() : _inventory.getNonQuestSize()) <= (getInventoryLimit() * 0.8);
	}
	
	/**
	 * Checks if the actor has any pet items.
	 * @return {@code true} if there are pet items, {@code false} otherwise.
	 */
	public boolean havePetInvItems()
	{
		return _petItems;
	}
	
	/**
	 * Updates the pet inventory status.<br>
	 * Sets whether the pet currently has items.
	 * @param haveit The new status to set. Use {@code true} if they have items and {@code false} otherwise.
	 */
	public void setPetInvItems(boolean haveit)
	{
		_petItems = haveit;
	}
	
	/**
	 * Checks the database to see if the pet has any items.<br>
	 * Updates the internal state of the pet inventory.<br>
	 * Logs an error if the database query fails.
	 */
	private void restorePetInventoryItems()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT object_id FROM `items` WHERE `owner_id`=? AND (`loc`='PET' OR `loc`='PET_EQUIP') LIMIT 1;"))
		{
			ps.setInt(1, getObjectId());
			try (ResultSet rs = ps.executeQuery())
			{
				setPetInvItems(rs.next() && (rs.getInt("object_id") > 0));
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not check Items in Pet Inventory for playerId: " + getObjectId(), e);
		}
	}
	
	/**
	 * Retrieves the command used for admin confirmation.<br>
	 * This value is stored in the {@code _adminConfirmCmd} field.
	 * @return The string representing the admin confirmation command.
	 */
	public String getAdminConfirmCmd()
	{
		return _adminConfirmCmd;
	}
	
	/**
	 * Sets the command required for administrator confirmation.<br>
	 * This value is used to verify actions performed by administrators.
	 * @param adminConfirmCmd The {@code String} representing the confirmation command.
	 */
	public void setAdminConfirmCmd(String adminConfirmCmd)
	{
		_adminConfirmCmd = adminConfirmCmd;
	}
	
	/**
	 * Saves the current recommendation data to the database.<br>
	 * This method updates the character recommendation bonus table.<br>
	 * It handles the calculation of remaining time based on the active task.
	 * @param cancelRecoTask Set to {@code true} to stop the active recommendation task.
	 */
	public void storeRecommendations(boolean cancelRecoTask)
	{
		long recoTaskEnd = 0;
		if ((_nevitHourglassTask != null) && !_nevitHourglassTask.isDone())
		{
			recoTaskEnd = _nevitHourglassTask.getDelay(TimeUnit.MILLISECONDS);
			if (cancelRecoTask)
			{
				_nevitHourglassTask.cancel(false);
				_nevitHourglassTask = null;
			}
		}
		
		final int objectId = getObjectId();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("REPLACE INTO character_reco_bonus (charId,rec_have,rec_left,time_left) VALUES (?,?,?,?)"))
		{
			ps.setInt(1, objectId);
			ps.setInt(2, _recommendations.getHave());
			ps.setInt(3, _recommendations.getLeft());
			ps.setLong(4, getStat().hasPausedNevitHourglass() ? _recommendations.restore() : recoTaskEnd);
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not update Recommendations for player: " + objectId, e);
		}
	}
	
	/**
	 * Checks and manages the recommendation bonus tasks for the player.<br>
	 * This method initializes the periodic task to provide new recommendations.<br>
	 * It also triggers the initial storage of recommendation data.
	 */
	public void checkRecoBonusTask()
	{
		// Create bonus task
		startNevitHourglassTask();
		
		// Create task to give new recommendations.
		_recommendations.startGiveTask();
		
		// Store new data.
		storeRecommendations(false);
	}
	
	/**
	 * Starts the Nevit Hourglass bonus task for the player.<br>
	 * This method checks if the task is already running.<br>
	 * It loads recommendation data and schedules a {@code RecoBonusTaskEnd} if time remains.<br>
	 * Finally, it sends an {@code ExVoteSystemInfo} packet to the player.
	 */
	public void startNevitHourglassTask()
	{
		if (_nevitHourglassTask == null)
		{
			// Load data
			final long taskTime = _recommendations.restore();
			if (taskTime > 0)
			{
				// If player have some timeleft, start bonus task
				_nevitHourglassTask = ThreadPool.schedule(new RecoBonusTaskEnd(this), taskTime);
			}
			
			sendPacket(new ExVoteSystemInfo(this));
		}
	}
	
	/**
	 * Stops the active Nevit Hourglass task.<br>
	 * This method cancels the {@code _nevitHourglassTask} if it is currently running.<br>
	 * It then sets the task reference to {@code null}.
	 */
	public void stopNevitHourglassTask()
	{
		if (_nevitHourglassTask != null)
		{
			_nevitHourglassTask.cancel(false);
			_nevitHourglassTask = null;
		}
	}
	
	/**
	 * Retrieves the remaining time for the Nevit Hourglass.<br>
	 * It returns the delay in seconds if a task exists.<br>
	 * If no task is active, it returns {@code 0}.
	 * @return The number of seconds remaining or {@code 0} if no task is running.
	 */
	public int getNevitHourglassTime()
	{
		if (_nevitHourglassTask != null)
		{
			return (int) Math.max(0, _nevitHourglassTask.getDelay(TimeUnit.SECONDS));
		}
		
		return 0;
	}
	
	/**
	 * Checks if the Nevit Hourglass is currently active.<br>
	 * It returns {@code true} if there is remaining time or if it is paused.
	 * @return {@code true} if active, {@code false} otherwise.
	 */
	public boolean isNevitHourglassActive()
	{
		return (getNevitHourglassTime() > 0) || getStat().hasPausedNevitHourglass();
	}
	
	/**
	 * Checks the current status of the Nevit Hourglass.<br>
	 * It determines if the hourglass is paused, active, or in maintenance mode.
	 * @return an {@code int} representing the current state.
	 */
	public int getNevitHourglassStatus()
	{
		if (getStat().hasPausedNevitHourglass())
		{
			return NEVIT_HOURGLASS_PAUSED;
		}
		else if (getNevitHourglassTime() > 0)
		{
			return NEVIT_HOURGLASS_ACTIVE;
		}
		else
		{
			return NEVIT_HOURGLASS_MAINTAIN;
		}
	}
	
	/**
	 * Calculates the bonus amount from a Nevit Hourglass.<br>
	 * This method checks if the player is online and has an active hourglass.<br>
	 * It uses the player's level and current experience to determine the reward.
	 * @return The calculated bonus value as an {@code int}.
	 */
	public int getNevitHourglassBonus()
	{
		if (_isOnline && (_recommendations.getHave() != 0) && isNevitHourglassActive())
		{
			final int lvl = getLevel() / 10;
			final int exp = (Math.min(100, _recommendations.getHave()) - 1) / 10;
			return NEVIT_HOURGLASS_BONUS[lvl][exp];
		}
		
		return 0;
	}
	
	/**
	 * Calculates the current Nevit Hourglass multiplier.<br>
	 * This value is used to determine bonus rates for online players.<br>
	 * It checks if the player is online and has an active hourglass.
	 * @return The calculated multiplier as a {@code double}.
	 */
	public double getNevitHourglassMultiplier()
	{
		double multiplier = 1.0;
		if (_isOnline && (_recommendations.getHave() != 0) && isNevitHourglassActive())
		{
			final double bonus = getNevitHourglassBonus();
			if (bonus > 0)
			{
				multiplier += (bonus / 100);
			}
		}
		
		return multiplier;
	}
	
	/**
	 * Updates the premium status of the player.<br>
	 * Sets the {@code _premiumStatus} field to the provided value.
	 * @param premiumStatus The new premium status to set. Use {@code true} for premium or {@code false} for non-premium.
	 */
	public void setPremiumStatus(boolean premiumStatus)
	{
		_premiumStatus = premiumStatus;
	}
	
	/**
	 * Checks if the player currently has an active premium status.<br>
	 * This depends on both the global configuration and the individual player state.
	 * @return {@code true} if the premium system is enabled and the player is a premium member, {@code false} otherwise.
	 */
	public boolean hasPremiumStatus()
	{
		return PremiumSystemConfig.PREMIUM_SYSTEM_ENABLED && _premiumStatus;
	}
	
	/**
	 * Sets the name of the last Game Master who handled a petition.<br>
	 * This value is stored in the {@code _lastPetitionGmName} field.
	 * @param gmName The name of the Game Master to store.
	 */
	public void setLastPetitionGmName(String gmName)
	{
		_lastPetitionGmName = gmName;
	}
	
	/**
	 * Retrieves the name of the last GM who handled a petition.<br>
	 * This value is stored in the {@code _lastPetitionGmName} field.
	 * @return The name of the last petition GM as a {@code String}.
	 */
	public String getLastPetitionGmName()
	{
		return _lastPetitionGmName;
	}
	
	/**
	 * Retrieves the current list of contacts.
	 * @return a {@code ContactList} containing all contacts.
	 */
	public ContactList getContactList()
	{
		return _contactList;
	}
	
	/**
	 * Returns the timestamp when the actor is allowed to move again.<br>
	 * This value represents a point in time used for movement restrictions.
	 * @return The {@code long} timestamp of the next allowed movement.
	 */
	public long getNotMoveUntil()
	{
		return _notMoveUntil;
	}
	
	/**
	 * Updates the timestamp for when movement is restricted.<br>
	 * This method sets {@code _notMoveUntil} to the current time plus a configured delay.<br>
	 * It uses the value defined in {@code PlayerConfig.PLAYER_MOVEMENT_BLOCK_TIME}.
	 */
	public void updateNotMoveUntil()
	{
		_notMoveUntil = System.currentTimeMillis() + PlayerConfig.PLAYER_MOVEMENT_BLOCK_TIME;
	}
	
	/**
	 * Checks if the current actor is a player.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the entity is a player.
	 */
	@Override
	public boolean isPlayer()
	{
		return true;
	}
	
	/**
	 * Converts the current actor into a {@code Player} object.<br>
	 * This method returns the current instance cast as a {@code Player}.
	 * @return the current {@code Player} instance.
	 */
	@Override
	public Player asPlayer()
	{
		return this;
	}
	
	/**
	 * Checks if the current active weapon can fire a charged shot.<br>
	 * This method verifies that a weapon is equipped and supports the specified {@code ShotType}.
	 * @param type The type of shot to check.
	 * @return {@code true} if the weapon exists and supports the shot, {@code false} otherwise.
	 */
	@Override
	public boolean isChargedShot(ShotType type)
	{
		final Item weapon = getActiveWeaponInstance();
		return (weapon != null) && weapon.isChargedShot(type);
	}
	
	/**
	 * Updates the charged shot status for the currently active weapon.<br>
	 * This method checks if a weapon is equipped before applying the change.
	 * @param type The {@code ShotType} to modify.
	 * @param charged The {@code boolean} value representing the charge state.
	 */
	@Override
	public void setChargedShot(ShotType type, boolean charged)
	{
		final Item weapon = getActiveWeaponInstance();
		if (weapon != null)
		{
			weapon.setChargedShot(type, charged);
		}
	}
	
	/**
	 * Retrieves a specific custom skill from the internal collection.<br>
	 * This method looks up the skill using the provided unique identifier.
	 * @param skillId The unique ID of the custom skill to retrieve.
	 * @return The {@code Skill} object if found, or {@code null} if it does not exist.
	 */
	public Skill getCustomSkill(int skillId)
	{
		return (_customSkills != null) ? _customSkills.get(skillId) : null;
	}
	
	/**
	 * Adds a unique custom skill to the internal collection.<br>
	 * This method checks if the {@code Skill} object is not {@code null}.<br>
	 * It also ensures the display ID does not match the base ID.<br>
	 * The skill is stored in a {@code ConcurrentHashMap} using its display ID as the key.
	 * @param skill The {@code Skill} object to be added.
	 */
	private void addCustomSkill(Skill skill)
	{
		if (skill == null)
		{
			return;
		}
		
		final int displayId = skill.getDisplayId();
		if (displayId == skill.getId())
		{
			return;
		}
		
		if (_customSkills == null)
		{
			_customSkills = new ConcurrentHashMap<>();
		}
		
		_customSkills.put(displayId, skill);
	}
	
	/**
	 * Removes a specific custom skill from the internal collection.<br>
	 * This method checks if the {@code Skill} object is not {@code null}.<br>
	 * It also verifies that the skill has a different display ID than its unique ID.<br>
	 * If these conditions are met, it removes the skill using its display ID.
	 * @param skill The {@code Skill} object to be removed.
	 */
	private void removeCustomSkill(Skill skill)
	{
		if ((skill != null) && (_customSkills != null) && (skill.getDisplayId() != skill.getId()))
		{
			_customSkills.remove(skill.getDisplayId());
		}
	}
	
	/**
	 * Checks if the character is allowed to be revived.
	 * @return {@code true} if revival is possible, {@code false} otherwise.
	 */
	@Override
	public boolean canRevive()
	{
		return _canRevive;
	}
	
	/**
	 * Sets whether the actor can be revived.<br>
	 * Use {@code true} to allow revival and {@code false} to prevent it.
	 * @param value The revive status to set.
	 */
	@Override
	public void setCanRevive(boolean value)
	{
		_canRevive = value;
	}
	
	/**
	 * Checks if the actor is currently involved in an event.<br>
	 * This returns {@code true} if the actor is registered for an event or is actively participating in one.
	 * @return {@code true} if the actor is registered or on an event, {@code false} otherwise.
	 */
	public boolean isRegisteredOnEvent()
	{
		return _isRegisteredOnEvent || _isOnEvent;
	}
	
	/**
	 * Sets whether the actor is registered to receive events.<br>
	 * This updates the internal {@code _isRegisteredOnEvent} flag.
	 * @param value The registration status to set. Use {@code true} to register or {@code false} to unregister.
	 */
	public void setRegisteredOnEvent(boolean value)
	{
		_isRegisteredOnEvent = value;
	}
	
	/**
	 * Checks if the current actor is currently participating in an event.
	 * @return {@code true} if the actor is on an event, {@code false} otherwise.
	 */
	@Override
	public boolean isOnEvent()
	{
		return _isOnEvent;
	}
	
	/**
	 * Sets whether the actor is currently processing an event.<br>
	 * Use {@code true} to enable event processing.<br>
	 * Use {@code false} to disable event processing.
	 * @param value The boolean state to set for event processing.
	 */
	public void setOnEvent(boolean value)
	{
		_isOnEvent = value;
	}
	
	/**
	 * Checks if the solo event is currently active.
	 * @return {@code true} if the solo event is enabled, {@code false} otherwise.
	 */
	public boolean isOnSoloEvent()
	{
		return _isOnSoloEvent;
	}
	
	/**
	 * Sets whether the solo event is currently active.<br>
	 * This updates the {@code _isOnSoloEvent} flag for the actor.
	 * @param value The boolean state to set for the solo event.
	 */
	public void setOnSoloEvent(boolean value)
	{
		_isOnSoloEvent = value;
	}
	
	/**
	 * Sets the specific arena for the block checker event.<br>
	 * This value determines which area is used for checking blocks.
	 * @param arena The {@code byte} value representing the target arena.
	 */
	public void setBlockCheckerArena(byte arena)
	{
		_handysBlockCheckerEventArena = arena;
	}
	
	/**
	 * Retrieves the arena identifier for the handy block checker event.
	 * @return The {@code int} value of the event arena.
	 */
	public int getBlockCheckerArena()
	{
		return _handysBlockCheckerEventArena;
	}
	
	/**
	 * Retrieves the current {@code KrateiArena} instance.
	 * @return The {@code KrateiArena} object.
	 */
	public KrateiArena getKrateiArena()
	{
		return _krateiArena;
	}
	
	/**
	 * Sets the current {@code KrateiArena} for this actor.<br>
	 * This method updates the internal arena reference.
	 * @param arena The {@code KrateiArena} to set.
	 */
	public void setKrateiArena(KrateiArena arena)
	{
		_krateiArena = arena;
	}
	
	/**
	 * Retrieves the total number of UCK kills.
	 * @return The current count of {@code _ucKills}.
	 */
	public int getUCKills()
	{
		return _ucKills;
	}
	
	/**
	 * Increments the unique kill count for the player.<br>
	 * This method updates the {@code _ucKills} counter.
	 */
	public void addKillCountUC()
	{
		_ucKills++;
	}
	
	/**
	 * Retrieves the total number of deaths for the user.
	 * @return The current death count as an {@code int}.
	 */
	public int getUCDeaths()
	{
		return _ucDeaths;
	}
	
	/**
	 * Increments the total death count for this character.<br>
	 * This method updates the {@code _ucDeaths} counter.
	 */
	public void addDeathCountUC()
	{
		_ucDeaths++;
	}
	
	/**
	 * Resets the user combat statistics to their default values.<br>
	 * This method sets both {@code _ucDeaths} and {@code _ucKills} to {@code 0}.
	 */
	public void cleanUCStats()
	{
		_ucDeaths = 0;
		_ucKills = 0;
	}
	
	/**
	 * Updates the current {@code UCState} for the player.<br>
	 * This method also updates the registration status based on whether the state is not {@code UC_STATE_NONE}.
	 * @param state The new state to set for the player.
	 */
	public void setUCState(int state)
	{
		setRegisteredOnEvent(state != UC_STATE_NONE);
		_ucState = state;
	}
	
	/**
	 * Retrieves the current state of the user character.
	 * @return The integer value representing the {@code _ucState}.
	 */
	public int getUCState()
	{
		return _ucState;
	}
	
	/**
	 * Sets the original character stats for the player.<br>
	 * These values are used as a baseline for calculations.
	 * @param cp The original character power value.
	 * @param hp The original health points value.
	 * @param mp The original mana points value.
	 */
	public void setOriginalCpHpMp(double cp, double hp, double mp)
	{
		_originalCp = cp;
		_originalHp = hp;
		_originalMp = mp;
	}
	
	/**
	 * Checks if the player has any variables assigned.<br>
	 * It returns {@code true} if the variable map is not {@code null}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if variables exist, {@code false} otherwise.
	 */
	public boolean hasVariables()
	{
		return getScript(PlayerVariables.class) != null;
	}
	
	/**
	 * Retrieves the variables associated with this player.<br>
	 * If no variables exist, a new {@code PlayerVariables} object is created and added.
	 * @return the {@code PlayerVariables} instance for this player.
	 */
	public PlayerVariables getVariables()
	{
		final PlayerVariables vars = getScript(PlayerVariables.class);
		return vars != null ? vars : addScript(new PlayerVariables(getObjectId()));
	}
	
	/**
	 * Checks if the account has any variables assigned.<br>
	 * This method retrieves the variable map from {@code AccountVariables}.<br>
	 * It returns {@code true} if the map is not {@code null}.
	 * @return {@code true} if variables exist, {@code false} otherwise.
	 */
	public boolean hasAccountVariables()
	{
		return getScript(AccountVariables.class) != null;
	}
	
	/**
	 * Retrieves the variables associated with the account.<br>
	 * It returns the existing {@code AccountVariables} if found.<br>
	 * If none exist, it creates and adds a new one using the current account name.
	 * @return The {@code AccountVariables} object for this account.
	 */
	public AccountVariables getAccountVariables()
	{
		final AccountVariables vars = getScript(AccountVariables.class);
		return vars != null ? vars : addScript(new AccountVariables(getAccountName()));
	}
	
	/**
	 * Retrieves the unique identifier for the player's class.<br>
	 * This method calls {@code getId()} on the current {@code PlayerClass}.
	 * @return the integer ID of the player's class.
	 */
	@Override
	public int getId()
	{
		return getPlayerClass().getId();
	}
	
	/**
	 * Checks if the current character is under a party ban.<br>
	 * This method queries the {@code PunishmentManager} for active restrictions.
	 * @return {@code true} if the character is banned from parties, {@code false} otherwise.
	 */
	public boolean isPartyBanned()
	{
		return PunishmentManager.getInstance().hasPunishment(getObjectId(), PunishmentAffect.CHARACTER, PunishmentType.PARTY_BAN);
	}
	
	/**
	 * Adds a new action to the player.<br>
	 * This method updates the internal action mask if the action is not already present.
	 * @param act The {@code PlayerAction} to add.
	 * @return {@code true} if the action was successfully added, or {@code false} if it already existed.
	 */
	public boolean addAction(PlayerAction act)
	{
		if (!hasAction(act))
		{
			_actionMask |= act.getMask();
			return true;
		}
		
		return false;
	}
	
	/**
	 * Removes a specific action from the player.<br>
	 * This method updates the internal {@code _actionMask}.
	 * @param act The {@code PlayerAction} to be removed.
	 * @return {@code true} if the action was successfully removed, or {@code false} if it did not exist.
	 */
	public boolean removeAction(PlayerAction act)
	{
		if (hasAction(act))
		{
			_actionMask &= ~act.getMask();
			return true;
		}
		
		return false;
	}
	
	/**
	 * Checks if the player has a specific action allowed.<br>
	 * It compares the {@code PlayerAction} mask against the current action mask.
	 * @param act The {@code PlayerAction} to check.
	 * @return {@code true} if all actions in the mask are allowed, {@code false} otherwise.
	 */
	public boolean hasAction(PlayerAction act)
	{
		final long mask = act.getMask();
		return (_actionMask & mask) == mask;
	}
	
	// High Five: Nevit's Bonus System
	private final Nevit _nevitSystem = new Nevit(this);
	
	/**
	 * Retrieves the {@code Nevit} system instance.<br>
	 * This method provides access to the core logic for handling nevits.
	 * @return The current {@code Nevit} system object.
	 */
	public Nevit getNevitSystem()
	{
		return _nevitSystem;
	}
	
	/**
	 * Sets whether the character possesses the Charm of Courage.<br>
	 * This updates the {@code _hasCharmOfCourage} flag.
	 * @param value The boolean state to set for the Charm of Courage.
	 */
	public void setCharmOfCourage(boolean value)
	{
		_hasCharmOfCourage = value;
		if (!value && (_charmOfCourageTask != null))
		{
			_charmOfCourageTask.cancel(false);
			_charmOfCourageTask = null;
		}
	}
	
	/**
	 * Starts the Charm of Courage state for a limited time.<br>
	 * When the time runs out the state ends and the client status icon is updated.
	 * @param time The duration in milliseconds.
	 */
	public void startCharmOfCourage(long time)
	{
		setCharmOfCourage(false);
		_hasCharmOfCourage = true;
		_charmOfCourageTask = ThreadPool.schedule(() ->
		{
			_charmOfCourageTask = null;
			_hasCharmOfCourage = false;
			sendPacket(new EtcStatusUpdate(this));
		}, time);
	}
	
	/**
	 * Checks if the character possesses the Charm of Courage.
	 * @return {@code true} if the charm is active, {@code false} otherwise.
	 */
	public boolean hasCharmOfCourage()
	{
		return _hasCharmOfCourage;
	}
	
	/**
	 * Checks if the current state is valid.<br>
	 * Returns {@code true} if the status is good.<br>
	 * Returns {@code false} otherwise.
	 * @return a boolean value representing the validity of the state.
	 */
	public boolean isGood()
	{
		return _isGood;
	}
	
	/**
	 * Checks if the actor is classified as evil.
	 * @return {@code true} if the actor is evil, {@code false} otherwise.
	 */
	public boolean isEvil()
	{
		return _isEvil;
	}
	
	/**
	 * Sets the actor's alignment to good.<br>
	 * This method sets {@code _isGood} to {@code true}.<br>
	 * It also sets {@code _isEvil} to {@code false}.
	 */
	public void setGood()
	{
		_isGood = true;
		_isEvil = false;
	}
	
	/**
	 * Sets the actor's alignment to evil.<br>
	 * This method updates the {@code _isGood} and {@code _isEvil} flags.
	 */
	public void setEvil()
	{
		_isGood = false;
		_isEvil = true;
	}
	
	/**
	 * Checks if this actor is currently at war with the specified target.<br>
	 * This method returns {@code true} only if both actors belong to clans that are at war.<br>
	 * It returns {@code false} if the target is {@code null} or if no clan relationship exists.
	 * @param target The {@code Creature} to check for a war status against.
	 * @return {@code true} if the actors are at war, {@code false} otherwise.
	 */
	public boolean isAtWarWith(Creature target)
	{
		if (target == null)
		{
			return false;
		}
		
		if ((_clan != null) && !isAcademyMember() && (target.getClan() != null) && !target.isAcademyMember())
		{
			return _clan.isAtWarWith(target.getClan());
		}
		
		return false;
	}
	
	/**
	 * Checks if the current actor is in the same party as the target.<br>
	 * This method returns {@code true} only if both actors are in a party and share the same leader.
	 * @param target The {@code Creature} to check against.
	 * @return {@code true} if they are in the same party, {@code false} otherwise.
	 */
	public boolean isInPartyWith(Creature target)
	{
		return isInParty() && target.isInParty() && (getParty().getLeaderObjectId() == target.getParty().getLeaderObjectId());
	}
	
	/**
	 * Checks if the current actor and the {@code target} are in the same command channel.<br>
	 * Both actors must be in a party first.<br>
	 * The parties must also share the same leader object ID.
	 * @param target The {@code Creature} to check against.
	 * @return {@code true} if both are in the same command channel, {@code false} otherwise.
	 */
	public boolean isInCommandChannelWith(Creature target)
	{
		if (isInParty() && target.isInParty() && getParty().isInCommandChannel() && target.getParty().isInCommandChannel())
		{
			return getParty().getCommandChannel().getLeaderObjectId() == target.getParty().getCommandChannel().getLeaderObjectId();
		}
		
		return false;
	}
	
	/**
	 * Checks if this actor belongs to the same clan as the target.<br>
	 * Both actors must have a valid clan ID for this to return {@code true}.
	 * @param target The {@code Creature} to check against.
	 * @return {@code true} if both are in the same clan, {@code false} otherwise.
	 */
	public boolean isInClanWith(Creature target)
	{
		return (getClanId() != 0) && (target.getClanId() != 0) && (getClanId() == target.getClanId());
	}
	
	/**
	 * Checks if the current actor is an ally of the specified {@code Creature}.<br>
	 * This method returns {@code true} only if both actors belong to the same non-zero alliance.
	 * @param target The {@code Creature} to check against.
	 * @return {@code true} if both are in the same alliance, {@code false} otherwise.
	 */
	public boolean isInAllyWith(Creature target)
	{
		return (getAllyId() != 0) && (target.getAllyId() != 0) && (getAllyId() == target.getAllyId());
	}
	
	/**
	 * Checks if this actor is currently in a duel with the specified {@code Creature}.<br>
	 * It verifies that both actors are in a duel and share the same duel ID.
	 * @param target The {@code Creature} to check against.
	 * @return {@code true} if both are in the same duel, {@code false} otherwise.
	 */
	public boolean isInDuelWith(Creature target)
	{
		return isInDuel() && target.isInDuel() && (getDuelId() == target.getDuelId());
	}
	
	/**
	 * Checks if the current actor and the target are on the same side of a siege.<br>
	 * This method verifies that both entities are in a siege zone and share the same side ID.
	 * @param target The {@code Creature} to compare against.
	 * @return {@code true} if they are on the same side, {@code false} otherwise.
	 */
	public boolean isOnSameSiegeSideWith(Creature target)
	{
		return (getSiegeState() > 0) && isInsideZone(ZoneId.SIEGE) && (getSiegeState() == target.getSiegeState()) && (getSiegeSide() == target.getSiegeSide());
	}
	
	/**
	 * Retrieves the current game points for the player.<br>
	 * This value is stored in the account variables.<br>
	 * It returns 0 if no points are found.
	 * @return The number of game points as a {@code long}.
	 */
	public long getGamePoints()
	{
		return getAccountVariables().getInt(GAME_POINTS_VAR, 0);
	}
	
	/**
	 * Updates the current game points for the player.<br>
	 * This method ensures that the value is never less than {@code 0}.<br>
	 * The change is saved immediately to the account variables.
	 * @param points The new amount of game points to set.
	 */
	public void setGamePoints(long points)
	{
		// Immediate store upon change.
		final AccountVariables vars = getAccountVariables();
		vars.set(GAME_POINTS_VAR, Math.max(points, 0));
		vars.storeMe();
	}
	
	/**
	 * Checks if the actor can receive experience based on its current state.<br>
	 * It returns a {@code TerminateReturn} object with all flags set to {@code false} if the actor is dead.<br>
	 * Otherwise, it returns an object with all flags set to {@code true}.
	 * @return A {@code TerminateReturn} indicating whether experience processing should continue.
	 */
	private TerminateReturn onExperienceReceived()
	{
		if (isDead())
		{
			return new TerminateReturn(false, false, false);
		}
		
		return new TerminateReturn(true, true, true);
	}
	
	/**
	 * Disables the experience gain for the player.<br>
	 * This method adds a listener to handle changes in playable experience.<br>
	 * It ensures that {@code onExperienceReceived()} is triggered when experience changes.
	 */
	public void disableExpGain()
	{
		addListener(new FunctionEventListener(this, EventType.ON_PLAYABLE_EXP_CHANGED, (OnPlayableExpChanged _) -> onExperienceReceived(), this));
	}
	
	/**
	 * Enables experience gain for the actor.<br>
	 * This method removes any listeners that prevent the owner from gaining experience.
	 */
	public void enableExpGain()
	{
		removeListenerIf(EventType.ON_PLAYABLE_EXP_CHANGED, listener -> listener.getOwner() == this);
	}
	
	/**
	 * Updates the inventory data for the player.<br>
	 * This method cancels any existing update task and schedules a new one.<br>
	 * It sends the updated packet to the client after a short delay.
	 * @param iu The {@code InventoryUpdate} object containing the new item entries.
	 */
	public void sendInventoryUpdate(InventoryUpdate iu)
	{
		if (_inventoryUpdateTask != null)
		{
			_inventoryUpdateTask.cancel(false);
		}
		
		_inventoryUpdate.putAll(iu.getItemEntries());
		
		_inventoryUpdateTask = ThreadPool.schedule(() ->
		{
			sendPacket(_inventoryUpdate);
		}, 100);
	}
	
	/**
	 * Sends the pending inventory update now instead of waiting for the scheduled task.
	 */
	public void flushInventoryUpdate()
	{
		if (_inventoryUpdateTask != null)
		{
			_inventoryUpdateTask.cancel(false);
			_inventoryUpdateTask = null;
		}
		
		sendPacket(_inventoryUpdate);
	}
	
	/**
	 * Sends the item list packet to the client.<br>
	 * This method schedules a task to update the inventory and weight.<br>
	 * It cancels any existing pending tasks before starting a new one.
	 * @param open The state of whether the item list should be opened.
	 */
	public void sendItemList(boolean open)
	{
		if (_itemListTask != null)
		{
			_itemListTask.cancel(false);
		}
		
		_itemListTask = ThreadPool.schedule(() ->
		{
			sendPacket(new ItemList(this, open));
		}, 250);
	}
	
	/**
	 * Stops all active background tasks associated with this entity.<br>
	 * This method cancels various scheduled tasks such as mount feeds, fame updates, and quest timers.<br>
	 * It also clears the internal collections of timer holders and schedules.
	 */
	public void stopAllTasks()
	{
		if ((_mountFeedTask != null) && !_mountFeedTask.isDone() && !_mountFeedTask.isCancelled())
		{
			_mountFeedTask.cancel(false);
			_mountFeedTask = null;
		}
		
		if ((_dismountTask != null) && !_dismountTask.isDone() && !_dismountTask.isCancelled())
		{
			_dismountTask.cancel(false);
			_dismountTask = null;
		}
		
		if ((_fameTask != null) && !_fameTask.isDone() && !_fameTask.isCancelled())
		{
			_fameTask.cancel(false);
			_fameTask = null;
		}
		
		if ((_vitalityTask != null) && !_vitalityTask.isDone() && !_vitalityTask.isCancelled())
		{
			_vitalityTask.cancel(false);
			_vitalityTask = null;
		}
		
		if ((_teleportWatchdog != null) && !_teleportWatchdog.isDone() && !_teleportWatchdog.isCancelled())
		{
			_teleportWatchdog.cancel(false);
			_teleportWatchdog = null;
		}
		
		if ((_taskForFish != null) && !_taskForFish.isDone() && !_taskForFish.isCancelled())
		{
			_taskForFish.cancel(false);
			_taskForFish = null;
		}
		
		if ((_chargeTask != null) && !_chargeTask.isDone() && !_chargeTask.isCancelled())
		{
			_chargeTask.cancel(false);
			_chargeTask = null;
		}
		
		if ((_soulTask != null) && !_soulTask.isDone() && !_soulTask.isCancelled())
		{
			_soulTask.cancel(false);
			_soulTask = null;
		}
		
		if ((_taskRentPet != null) && !_taskRentPet.isDone() && !_taskRentPet.isCancelled())
		{
			_taskRentPet.cancel(false);
			_taskRentPet = null;
		}
		
		if ((_taskWater != null) && !_taskWater.isDone() && !_taskWater.isCancelled())
		{
			_taskWater.cancel(false);
			_taskWater = null;
		}
		
		if ((_taskWarnUserTakeBreak != null) && !_taskWarnUserTakeBreak.isDone() && !_taskWarnUserTakeBreak.isCancelled())
		{
			_taskWarnUserTakeBreak.cancel(false);
			_taskWarnUserTakeBreak = null;
		}
		
		synchronized (_scriptTimers)
		{
			for (ScriptTimer timer : _scriptTimers)
			{
				timer.cancelTask();
			}
			
			_scriptTimers.clear();
		}
	}
	
	/**
	 * Adds a new {@code ScriptTimer} to the internal collection.<br>
	 * This method ensures thread safety during the addition process.
	 * @param timer The {@code ScriptTimer} instance to be added.
	 */
	public void addScriptTimer(ScriptTimer timer)
	{
		synchronized (_scriptTimers)
		{
			_scriptTimers.add(timer);
		}
	}
	
	/**
	 * Removes a specific timer from the internal collection.<br>
	 * This method ensures that the {@code ScriptTimer} is no longer tracked by the system.
	 * @param timer The {@code ScriptTimer} instance to be removed.
	 */
	public void removeScriptTimer(ScriptTimer timer)
	{
		synchronized (_scriptTimers)
		{
			_scriptTimers.remove(timer);
		}
	}
	
	/**
	 * Sets the servitor share distribution for the player.<br>
	 * This method updates the {@code _servitorShare} field with a new map.
	 * @param map A {@code Map} containing {@code Stat} keys and their corresponding {@code Double} values.
	 */
	public void setServitorShare(Map<Stat, Double> map)
	{
		_servitorShare = map;
	}
	
	/**
	 * Calculates the bonus multiplier for a specific stat from the servitor share.<br>
	 * It returns the value associated with the {@code Stat} if it exists.<br>
	 * If no bonus is defined, it returns a default value of {@code 1.0}.
	 * @param stat The {@code Stat} to check for a bonus.
	 * @return The bonus multiplier as a {@code double}.
	 */
	public double getServitorShareBonus(Stat stat)
	{
		final Map<Stat, Double> stats = _servitorShare;
		if (stats == null)
		{
			return 1.0d;
		}
		
		final Double val = stats.get(stat);
		if (val == null)
		{
			return 1.0d;
		}
		
		return val;
	}
	
	/**
	 * Retrieves the current auto-play settings.
	 * @return the {@code AutoPlaySettingsHolder} object containing the settings.
	 */
	public AutoPlaySettingsHolder getAutoPlaySettings()
	{
		return _autoPlaySettings;
	}
	
	/**
	 * Retrieves the current auto-use settings for this actor.
	 * @return the {@code AutoUseSettingsHolder} containing the configuration.
	 */
	public AutoUseSettingsHolder getAutoUseSettings()
	{
		return _autoUseSettings;
	}
	
	/**
	 * Sets whether the actor is currently in auto-play mode.<br>
	 * If {@code false}, it may remove the actor from offline play if configured.
	 * @param value The boolean state to set for auto-playing.
	 */
	public void setAutoPlaying(boolean value)
	{
		_autoPlaying.set(value);
		
		if (!value && _offlineMode.isPlayRunning() && OfflinePlayConfig.RESTORE_AUTO_PLAY_OFFLINERS)
		{
			OfflinePlayTable.getInstance().removeOfflinePlay(this);
		}
	}
	
	/**
	 * Checks if the actor is currently in auto-play mode.
	 * @return {@code true} if auto-playing, {@code false} otherwise.
	 */
	public boolean isAutoPlaying()
	{
		return _autoPlaying.get();
	}
}
