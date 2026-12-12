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
package quests;

import java.util.logging.Level;
import java.util.logging.Logger;

import quests.Q00032_AnObviousLie.Q00032_AnObviousLie;
import quests.Q00033_MakeAPairOfDressShoes.Q00033_MakeAPairOfDressShoes;
import quests.Q00034_InSearchOfCloth.Q00034_InSearchOfCloth;
import quests.Q00035_FindGlitteringJewelry.Q00035_FindGlitteringJewelry;
import quests.Q00036_MakeASewingKit.Q00036_MakeASewingKit;
import quests.Q00037_MakeFormalWear.Q00037_MakeFormalWear;
import quests.Q00040_ASpecialOrder.Q00040_ASpecialOrder;
import quests.Q00115_TheOtherSideOfTruth.Q00115_TheOtherSideOfTruth;
import quests.Q00119_LastImperialPrince.Q00119_LastImperialPrince;
import quests.Q00337_AudienceWithTheLandDragon.Q00337_AudienceWithTheLandDragon;
import quests.Q00452_FindingtheLostSoldiers.Q00452_FindingtheLostSoldiers;
import quests.Q00453_NotStrongEnoughAlone.Q00453_NotStrongEnoughAlone;
import quests.Q00454_CompletelyLost.Q00454_CompletelyLost;
import quests.Q00459_TheVillainOfTheUndergroundMineTeredor.Q00459_TheVillainOfTheUndergroundMineTeredor;
import quests.Q00460_PreciousResearchMaterial.Q00460_PreciousResearchMaterial;
import quests.Q00465_WeAreFriends.Q00465_WeAreFriends;
import quests.Q00466_PlacingMySmallPower.Q00466_PlacingMySmallPower;
import quests.Q00468_BeLostInTheMysteriousScent.Q00468_BeLostInTheMysteriousScent;
import quests.Q00469_SuspiciousGardener.Q00469_SuspiciousGardener;
import quests.Q00471_BreakingThroughTheEmeraldSquare.Q00471_BreakingThroughTheEmeraldSquare;
import quests.Q00472_ChallengeSteamCorridor.Q00472_ChallengeSteamCorridor;
import quests.Q00473_InTheCoralGarden.Q00473_InTheCoralGarden;
import quests.Q00493_KickingOutUnwelcomeGuests.Q00493_KickingOutUnwelcomeGuests;
import quests.Q00494_IncarnationOfGreedZellakaGroup.Q00494_IncarnationOfGreedZellakaGroup;
import quests.Q00495_IncarnationOfJealousyPellineGroup.Q00495_IncarnationOfJealousyPellineGroup;
import quests.Q00496_IncarnationOfGluttonyKaliosGroup.Q00496_IncarnationOfGluttonyKaliosGroup;
import quests.Q00497_IncarnationOfGreedZellakaSolo.Q00497_IncarnationOfGreedZellakaSolo;
import quests.Q00498_IncarnationOfJealousyPellineSolo.Q00498_IncarnationOfJealousyPellineSolo;
import quests.Q00499_IncarnationOfGluttonyKaliosSolo.Q00499_IncarnationOfGluttonyKaliosSolo;
import quests.Q00500_BrothersBoundInChains.Q00500_BrothersBoundInChains;
import quests.Q00504_CompetitionForTheBanditStronghold.Q00504_CompetitionForTheBanditStronghold;
import quests.Q00511_AwlUnderFoot.Q00511_AwlUnderFoot;
import quests.Q00512_BladeUnderFoot.Q00512_BladeUnderFoot;
import quests.Q00513_RequestFromTheRedLibraGuildFieldOfSilence.Q00513_RequestFromTheRedLibraGuildFieldOfSilence;
import quests.Q00514_RequestFromTheRedLibraGuildFieldOfWhispers.Q00514_RequestFromTheRedLibraGuildFieldOfWhispers;
import quests.Q00515_RedLibraRequestPlainsOfTheLizardmen.Q00515_RedLibraRequestPlainsOfTheLizardmen;
import quests.Q00516_RedLibraRequestSelMahumTrainingGrounds.Q00516_RedLibraRequestSelMahumTrainingGrounds;
import quests.Q00517_RedLibraRequestAlligatorIsland.Q00517_RedLibraRequestAlligatorIsland;
import quests.Q00518_RedLibraRequestTanorCanyon.Q00518_RedLibraRequestTanorCanyon;
import quests.Q00519_RequestFromTheRedLibraGuildIvoryTowerCrater.Q00519_RequestFromTheRedLibraGuildIvoryTowerCrater;
import quests.Q00520_RequestFromTheRedLibraGuildBrekasStronghold.Q00520_RequestFromTheRedLibraGuildBrekasStronghold;
import quests.Q00521_RequestFromTheRedLibraGuildIsleOfPrayer.Q00521_RequestFromTheRedLibraGuildIsleOfPrayer;
import quests.Q00525_SnowsPleaAltarOfEvil.Q00525_SnowsPleaAltarOfEvil;
import quests.Q00526_SnowsPleaFairySettlement.Q00526_SnowsPleaFairySettlement;
import quests.Q00527_SnowsPleaIsleOfSouls.Q00527_SnowsPleaIsleOfSouls;
import quests.Q00528_SnowsPleaSealOfShilen.Q00528_SnowsPleaSealOfShilen;
import quests.Q00530_SnowsPleaRaidersCrossroads.Q00530_SnowsPleaRaidersCrossroads;
import quests.Q00531_SnowsPleaSilentValley.Q00531_SnowsPleaSilentValley;
import quests.Q00532_SnowsPleaHellbound.Q00532_SnowsPleaHellbound;
import quests.Q00533_SnowsPleaEnchantedValley.Q00533_SnowsPleaEnchantedValley;
import quests.Q00534_SnowsPleaGiantsCave.Q00534_SnowsPleaGiantsCave;
import quests.Q00535_SnowsPleaGardenOfSpirits.Q00535_SnowsPleaGardenOfSpirits;
import quests.Q00536_SnowsPleaAteliaFortress.Q00536_SnowsPleaAteliaFortress;
import quests.Q00537_SnowsPleaSuperion.Q00537_SnowsPleaSuperion;
import quests.Q00538_SnowsPleaShadowOfTheMotherTree.Q00538_SnowsPleaShadowOfTheMotherTree;
import quests.Q00539_SnowsPleaAteliaRefinery.Q00539_SnowsPleaAteliaRefinery;
import quests.Q00540_SnowsPleaSeaOfSpores.Q00540_SnowsPleaSeaOfSpores;
import quests.Q00541_SnowsPleaFieldOfSilence.Q00541_SnowsPleaFieldOfSilence;
import quests.Q00542_SnowsPleaFieldOfWhispers.Q00542_SnowsPleaFieldOfWhispers;
import quests.Q00543_SnowsPleaKartiasLabyrinth.Q00543_SnowsPleaKartiasLabyrinth;
import quests.Q00544_SnowsPleaCrystalPrisonBaylor.Q00544_SnowsPleaCrystalPrisonBaylor;
import quests.Q00545_SnowsPleaNightmareKamaloka.Q00545_SnowsPleaNightmareKamaloka;
import quests.Q00546_SnowsPleaEmbryoCommandPost.Q00546_SnowsPleaEmbryoCommandPost;
import quests.Q00547_SnowsPleaAltarOfShilen.Q00547_SnowsPleaAltarOfShilen;
import quests.Q00548_SnowsPleaFallenEmperorsThrone.Q00548_SnowsPleaFallenEmperorsThrone;
import quests.Q00549_SnowsPleaFallOfEtina.Q00549_SnowsPleaFallOfEtina;
import quests.Q00550_SnowsPleaKrofinsNest.Q00550_SnowsPleaKrofinsNest;
import quests.Q00551_OlympiadStarter.Q00551_OlympiadStarter;
import quests.Q00553_OlympiadUndefeated.Q00553_OlympiadUndefeated;
import quests.Q00555_RedLibraRequestAteliaRefinery.Q00555_RedLibraRequestAteliaRefinery;
import quests.Q00556_RedLibraRequestFallenEmperorsThrone.Q00556_RedLibraRequestFallenEmperorsThrone;
import quests.Q00557_RedLibraRequestFallOfEtina.Q00557_RedLibraRequestFallOfEtina;
import quests.Q00558_RequestFromTheRedLibraGuildSeaOfSpores.Q00558_RequestFromTheRedLibraGuildSeaOfSpores;
import quests.Q00559_RequestFromTheRedLibraGuildKrofinsNest.Q00559_RequestFromTheRedLibraGuildKrofinsNest;
import quests.Q00561_BasicMissionHarnakUndergroundRuins.Q00561_BasicMissionHarnakUndergroundRuins;
import quests.Q00564_BasicMissionKartiasLabyrinthSolo.Q00564_BasicMissionKartiasLabyrinthSolo;
import quests.Q00567_BasicMissionIsleOfSouls.Q00567_BasicMissionIsleOfSouls;
import quests.Q00568_SpecialMissionNornilsCave.Q00568_SpecialMissionNornilsCave;
import quests.Q00569_BasicMissionSealOfShilen.Q00569_BasicMissionSealOfShilen;
import quests.Q00570_SpecialMissionKartiasLabyrinthParty.Q00570_SpecialMissionKartiasLabyrinthParty;
import quests.Q00571_SpecialMissionProofOfUnityFieldRaid.Q00571_SpecialMissionProofOfUnityFieldRaid;
import quests.Q00572_SpecialMissionProofOfCourageFieldRaid.Q00572_SpecialMissionProofOfCourageFieldRaid;
import quests.Q00573_SpecialMissionProofOfStrengthFieldRaid.Q00573_SpecialMissionProofOfStrengthFieldRaid;
import quests.Q00574_SpecialMissionNornilsGarden.Q00574_SpecialMissionNornilsGarden;
import quests.Q00576_SpecialMissionDefeatSpezion.Q00576_SpecialMissionDefeatSpezion;
import quests.Q00577_BasicMissionSilentValley.Q00577_BasicMissionSilentValley;
import quests.Q00578_BasicMissionCemetery.Q00578_BasicMissionCemetery;
import quests.Q00580_BeyondTheMemories.Q00580_BeyondTheMemories;
import quests.Q00585_CantGoAgainstTheTime.Q00585_CantGoAgainstTheTime;
import quests.Q00586_MutatedCreatures.Q00586_MutatedCreatures;
import quests.Q00587_MoreAggressiveOperation.Q00587_MoreAggressiveOperation;
import quests.Q00588_HeadOnCrash.Q00588_HeadOnCrash;
import quests.Q00589_ASecretChange.Q00589_ASecretChange;
import quests.Q00590_ToEachTheirOwn.Q00590_ToEachTheirOwn;
import quests.Q00591_GreatAmbitions.Q00591_GreatAmbitions;
import quests.Q00592_SnowsPleaMonstersFromThreeAreas.Q00592_SnowsPleaMonstersFromThreeAreas;
import quests.Q00593_BasicMissionPaganTemple.Q00593_BasicMissionPaganTemple;
import quests.Q00594_BasicMissionDimensionalRift.Q00594_BasicMissionDimensionalRift;
import quests.Q00595_SpecialMissionRaidersCrossroads.Q00595_SpecialMissionRaidersCrossroads;
import quests.Q00596_SpecialMissionDefeatBaylor.Q00596_SpecialMissionDefeatBaylor;
import quests.Q00599_DemonsAndDimensionalEnergy.Q00599_DemonsAndDimensionalEnergy;
import quests.Q00600_KeyToTheRefiningProcess.Q00600_KeyToTheRefiningProcess;
import quests.Q00620_FourGoblets.Q00620_FourGoblets;
import quests.Q00655_AGrandPlanForTamingWildBeasts.Q00655_AGrandPlanForTamingWildBeasts;
import quests.Q00665_BasicTrainingForHunterGuildMember.Q00665_BasicTrainingForHunterGuildMember;
import quests.Q00666_HunterGuildMembersKnowledge.Q00666_HunterGuildMembersKnowledge;
import quests.Q00668_ABattleWithTheGiants.Q00668_ABattleWithTheGiants;
import quests.Q00669_DesperateFightWithTheDragons.Q00669_DesperateFightWithTheDragons;
import quests.Q00670_DefeatingTheLordOfSeed.Q00670_DefeatingTheLordOfSeed;
import quests.Q00671_PathToFindingThePast.Q00671_PathToFindingThePast;
import quests.Q00672_ArchenemyEmbryo.Q00672_ArchenemyEmbryo;
import quests.Q00673_BelethAmbition.Q00673_BelethAmbition;
import quests.Q00674_ChangesInTheShadowOfTheMotherTree.Q00674_ChangesInTheShadowOfTheMotherTree;
import quests.Q00675_WhatTheThreadOfThePastShows.Q00675_WhatTheThreadOfThePastShows;
import quests.Q00682_TheStrongInTheClosedSpace.Q00682_TheStrongInTheClosedSpace;
import quests.Q00708_AttackNeutralizeEmbryo1.Q00708_AttackNeutralizeEmbryo1;
import quests.Q00709_AttackNeutralizeEmbryo2.Q00709_AttackNeutralizeEmbryo2;
import quests.Q00710_AttackNeutralizeEmbryo3.Q00710_AttackNeutralizeEmbryo3;
import quests.Q00711_DefenseAllOutBattle1.Q00711_DefenseAllOutBattle1;
import quests.Q00712_DefenseAllOutBattle2.Q00712_DefenseAllOutBattle2;
import quests.Q00714_SupportInstallingDefenseBattery1.Q00714_SupportInstallingDefenseBattery1;
import quests.Q00726_LightWithinTheDarkness.Q00726_LightWithinTheDarkness;
import quests.Q00727_HopeWithinTheDarkness.Q00727_HopeWithinTheDarkness;
import quests.Q00732_RedLibrasRequestKartiasLabyrinth.Q00732_RedLibrasRequestKartiasLabyrinth;
import quests.Q00733_RedLibrasRequestCrystalPrisonBaylor.Q00733_RedLibrasRequestCrystalPrisonBaylor;
import quests.Q00734_RedLibraRequestNightmareKamaloka.Q00734_RedLibraRequestNightmareKamaloka;
import quests.Q00735_RedLibraRequestEmbryoCommandPost.Q00735_RedLibraRequestEmbryoCommandPost;
import quests.Q00736_RedLibraRequestAltarOfShilen.Q00736_RedLibraRequestAltarOfShilen;
import quests.Q00737_ASwordHiddenInASmile.Q00737_ASwordHiddenInASmile;
import quests.Q00738_DimensionalExplorationOfTheUnworldlyVisitors.Q00738_DimensionalExplorationOfTheUnworldlyVisitors;
import quests.Q00743_AtTheAltarOfOblivion.Q00743_AtTheAltarOfOblivion;
import quests.Q00749_TiesWithTheGuardians.Q00749_TiesWithTheGuardians;
import quests.Q00752_UncoverTheSecret.Q00752_UncoverTheSecret;
import quests.Q00753_ReactingToACrisis.Q00753_ReactingToACrisis;
import quests.Q00754_AssistingTheRebelForces.Q00754_AssistingTheRebelForces;
import quests.Q00755_InNeedOfPetras.Q00755_InNeedOfPetras;
import quests.Q00756_TopQualityPetra.Q00756_TopQualityPetra;
import quests.Q00757_TriolsMovement.Q00757_TriolsMovement;
import quests.Q00758_TheFallenKingsMen.Q00758_TheFallenKingsMen;
import quests.Q00759_TheDwarvenNightmareContinues.Q00759_TheDwarvenNightmareContinues;
import quests.Q00760_BlockTheExit.Q00760_BlockTheExit;
import quests.Q00773_ToCalmTheFlood.Q00773_ToCalmTheFlood;
import quests.Q00774_DreamingOfPeace.Q00774_DreamingOfPeace;
import quests.Q00775_RetrievingTheChaosFragment.Q00775_RetrievingTheChaosFragment;
import quests.Q00776_SlayDarkLordEkimus.Q00776_SlayDarkLordEkimus;
import quests.Q00777_SlayDarkLordTiat.Q00777_SlayDarkLordTiat;
import quests.Q00778_OperationRoaringFlame.Q00778_OperationRoaringFlame;
import quests.Q00779_UtilizeTheDarknessSeedOfDestruction.Q00779_UtilizeTheDarknessSeedOfDestruction;
import quests.Q00780_UtilizeTheDarknessSeedOfInfinity.Q00780_UtilizeTheDarknessSeedOfInfinity;
import quests.Q00781_UtilizeTheDarknessSeedOfAnnihilation.Q00781_UtilizeTheDarknessSeedOfAnnihilation;
import quests.Q00782_UtilizeTheDarknessSeedOfHellfire.Q00782_UtilizeTheDarknessSeedOfHellfire;
import quests.Q00783_VestigeOfTheMagicPower.Q00783_VestigeOfTheMagicPower;
import quests.Q00790_ObtainingFerinsTrust.Q00790_ObtainingFerinsTrust;
import quests.Q00792_TheSuperionGiants.Q00792_TheSuperionGiants;
import quests.Q00816_PlansToRepairTheStronghold.Q00816_PlansToRepairTheStronghold;
import quests.Q00823_DisappearedRaceNewFairy.Q00823_DisappearedRaceNewFairy;
import quests.Q00824_AttackTheCommandPost.Q00824_AttackTheCommandPost;
import quests.Q00826_InSearchOfTheSecretWeapon.Q00826_InSearchOfTheSecretWeapon;
import quests.Q00827_EinhasadsOrder.Q00827_EinhasadsOrder;
import quests.Q00828_EvasBlessing.Q00828_EvasBlessing;
import quests.Q00829_MaphrsSalvation.Q00829_MaphrsSalvation;
import quests.Q00830_TheWayOfTheGiantsPawn.Q00830_TheWayOfTheGiantsPawn;
import quests.Q00831_SayhasScheme.Q00831_SayhasScheme;
import quests.Q00833_DevilsTreasureTauti.Q00833_DevilsTreasureTauti;
import quests.Q00834_AgainstDragonclaw.Q00834_AgainstDragonclaw;
import quests.Q00835_PitiableMelisa.Q00835_PitiableMelisa;
import quests.Q00836_RequestFromTheBlackbirdClan.Q00836_RequestFromTheBlackbirdClan;
import quests.Q00837_RequestFromTheGiantTrackers.Q00837_RequestFromTheGiantTrackers;
import quests.Q00838_RequestFromTheMotherTreeGuardians.Q00838_RequestFromTheMotherTreeGuardians;
import quests.Q00839_RequestFromTheUnworldlyVisitors.Q00839_RequestFromTheUnworldlyVisitors;
import quests.Q00840_RequestFromTheKingdomsRoyalGuard.Q00840_RequestFromTheKingdomsRoyalGuard;
import quests.Q00842_CaptiveDemons.Q00842_CaptiveDemons;
import quests.Q00843_GiantEvolutionControl.Q00843_GiantEvolutionControl;
import quests.Q00844_GiantsTreasure.Q00844_GiantsTreasure;
import quests.Q00845_SabotageTheEmbryoSupplies.Q00845_SabotageTheEmbryoSupplies;
import quests.Q00846_BuildingUpStrength.Q00846_BuildingUpStrength;
import quests.Q00861_KainsChoice.Q00861_KainsChoice;
import quests.Q00863_RedLibraRequestShadowOfTheMotherTree.Q00863_RedLibraRequestShadowOfTheMotherTree;
import quests.Q00901_HowLavasaurusesAreMade.Q00901_HowLavasaurusesAreMade;
import quests.Q00903_TheCallOfAntharas.Q00903_TheCallOfAntharas;
import quests.Q00905_RefinedDragonBlood.Q00905_RefinedDragonBlood;
import quests.Q00906_TheCallOfValakas.Q00906_TheCallOfValakas;
import quests.Q00915_RedLibraRequestEnchantedValley.Q00915_RedLibraRequestEnchantedValley;
import quests.Q00916_RedLibraRequestGiantsCave.Q00916_RedLibraRequestGiantsCave;
import quests.Q00917_RedLibraRequestGardenOfSpirits.Q00917_RedLibraRequestGardenOfSpirits;
import quests.Q00918_RedLibraRequestAteliaFortress.Q00918_RedLibraRequestAteliaFortress;
import quests.Q00919_RedLibraRequestSuperion.Q00919_RedLibraRequestSuperion;
import quests.Q00923_ShinedustExtraction.Q00923_ShinedustExtraction;
import quests.Q00924_GiantOfTheRestorationRoom.Q00924_GiantOfTheRestorationRoom;
import quests.Q00926_30DaySearchOperation.Q00926_30DaySearchOperation;
import quests.Q00928_100DaySubjugationOperation.Q00928_100DaySubjugationOperation;
import quests.Q00929_SeekerRescue.Q00929_SeekerRescue;
import quests.Q00930_DisparagingThePhantoms.Q00930_DisparagingThePhantoms;
import quests.Q00931_MemoriesOfTheWind.Q00931_MemoriesOfTheWind;
import quests.Q00932_SayhasEnergy.Q00932_SayhasEnergy;
import quests.Q00937_ToReviveTheFishingGuild.Q00937_ToReviveTheFishingGuild;
import quests.Q00938_TheFishermansOtherHobby.Q00938_TheFishermansOtherHobby;
import quests.Q00985_AdventureGuildsSpecialRequestLv1.Q00985_AdventureGuildsSpecialRequestLv1;
import quests.Q00986_AdventureGuildsSpecialRequestLv2.Q00986_AdventureGuildsSpecialRequestLv2;
import quests.Q00987_AdventureGuildsSpecialRequestLv3.Q00987_AdventureGuildsSpecialRequestLv3;
import quests.Q00988_AdventureGuildsSpecialRequestLv4.Q00988_AdventureGuildsSpecialRequestLv4;
import quests.Q00989_AdventureGuildsSpecialRequestLv5.Q00989_AdventureGuildsSpecialRequestLv5;
import quests.Q01901_StormIsleFurtiveDeal.Q01901_StormIsleFurtiveDeal;
import quests.Q10282_ToTheSeedOfAnnihilation.Q10282_ToTheSeedOfAnnihilation;
import quests.Q10283_RequestOfIceMerchant.Q10283_RequestOfIceMerchant;
import quests.Q10284_AcquisitionOfDivineSword.Q10284_AcquisitionOfDivineSword;
import quests.Q10285_MeetingSirra.Q10285_MeetingSirra;
import quests.Q10286_ReunionWithSirra.Q10286_ReunionWithSirra;
import quests.Q10287_StoryOfThoseLeft.Q10287_StoryOfThoseLeft;
import quests.Q10297_GrandOpeningComeToOurPub.Q10297_GrandOpeningComeToOurPub;
import quests.Q10298_WastelandQueen.Q10298_WastelandQueen;
import quests.Q10303_CrossroadsBetweenLightAndDarkness.Q10303_CrossroadsBetweenLightAndDarkness;
import quests.Q10317_OrbisWitch.Q10317_OrbisWitch;
import quests.Q10318_DecayingDarkness.Q10318_DecayingDarkness;
import quests.Q10355_BlacksmithsSoul1.Q10355_BlacksmithsSoul1;
import quests.Q10356_BlacksmithsSoul2.Q10356_BlacksmithsSoul2;
import quests.Q10373_ExploringTheDimensionSealingTheDimension.Q10373_ExploringTheDimensionSealingTheDimension;
import quests.Q10381_ToTheSeedOfHellfire.Q10381_ToTheSeedOfHellfire;
import quests.Q10383_FergasonsOffer.Q10383_FergasonsOffer;
import quests.Q10386_MysteriousJourney.Q10386_MysteriousJourney;
import quests.Q10387_SoullessOne.Q10387_SoullessOne;
import quests.Q10388_ConspiracyBehindDoor.Q10388_ConspiracyBehindDoor;
import quests.Q10389_TheVoiceOfAuthority.Q10389_TheVoiceOfAuthority;
import quests.Q10418_TheImmortalPirateKing.Q10418_TheImmortalPirateKing;
import quests.Q10423_EmbryoStrongholdRaid.Q10423_EmbryoStrongholdRaid;
import quests.Q10445_AnImpendingThreat.Q10445_AnImpendingThreat;
import quests.Q10446_HitAndRun.Q10446_HitAndRun;
import quests.Q10447_TimingIsEverything.Q10447_TimingIsEverything;
import quests.Q10450_ADarkAmbition.Q10450_ADarkAmbition;
import quests.Q10454_FinalEmbryoApostle.Q10454_FinalEmbryoApostle;
import quests.Q10455_ElikiasLetter.Q10455_ElikiasLetter;
import quests.Q10457_KefensisIllusion.Q10457_KefensisIllusion;
import quests.Q10459_ASickAmbition.Q10459_ASickAmbition;
import quests.Q10501_ZakenEmbroideredSoulCloak.Q10501_ZakenEmbroideredSoulCloak;
import quests.Q10502_FreyaEmbroideredSoulCloak.Q10502_FreyaEmbroideredSoulCloak;
import quests.Q10503_FrintezzaEmbroideredSoulCloak.Q10503_FrintezzaEmbroideredSoulCloak;
import quests.Q10514_NewPathToGlory.Q10514_NewPathToGlory;
import quests.Q10515_NewWayForPride.Q10515_NewWayForPride;
import quests.Q10516_UnveiledFafurionTemple.Q10516_UnveiledFafurionTemple;
import quests.Q10517_FafurionsMinions.Q10517_FafurionsMinions;
import quests.Q10518_SucceedingThePriestess.Q10518_SucceedingThePriestess;
import quests.Q10519_ControllingYourTemper.Q10519_ControllingYourTemper;
import quests.Q10520_TempleGuardians.Q10520_TempleGuardians;
import quests.Q10533_OrfensAmbition.Q10533_OrfensAmbition;
import quests.Q10535_BlacksmithsSoul3.Q10535_BlacksmithsSoul3;
import quests.Q10537_KamaelDisarray.Q10537_KamaelDisarray;
import quests.Q10538_GiantsEvolution.Q10538_GiantsEvolution;
import quests.Q10539_EnergySupplyCutoffPlan.Q10539_EnergySupplyCutoffPlan;
import quests.Q10540_ThwartingMimirsPlan.Q10540_ThwartingMimirsPlan;
import quests.Q10554_ThisIsForYou.Q10554_ThisIsForYou;
import quests.Q10555_ChargeTowardAntharas.Q10555_ChargeTowardAntharas;
import quests.Q10556_ForgottenPowerStartOfFate.Q10556_ForgottenPowerStartOfFate;
import quests.Q10557_NewPowerWindsOfFate.Q10557_NewPowerWindsOfFate;
import quests.Q10558_HiddenInChaos.Q10558_HiddenInChaos;
import quests.Q10559_OnwardToTheLeader.Q10559_OnwardToTheLeader;
import quests.Q10563_ControlOfPower.Q10563_ControlOfPower;
import quests.Q10564_ConfirmGrowth.Q10564_ConfirmGrowth;
import quests.Q10565_ImpossibleIsNothing.Q10565_ImpossibleIsNothing;
import quests.Q10566_BestChoice.Q10566_BestChoice;
import quests.Q10567_SpecialMissionNornilsGarden.Q10567_SpecialMissionNornilsGarden;
import quests.Q10568_KamaelsTechnologicalAdvancement.Q10568_KamaelsTechnologicalAdvancement;
import quests.Q10569_DeclarationOfWar.Q10569_DeclarationOfWar;
import quests.Q10570_HurrahForKamaelsIndependence.Q10570_HurrahForKamaelsIndependence;
import quests.Q10571_StrategicReconciliation.Q10571_StrategicReconciliation;
import quests.Q10572_ToExpelTheEmbryosForces.Q10572_ToExpelTheEmbryosForces;
import quests.Q10575_LetsGoFishing.Q10575_LetsGoFishing;
import quests.Q10576_GlitteringWeapons.Q10576_GlitteringWeapons;
import quests.Q10577_TemperARustingBlade.Q10577_TemperARustingBlade;
import quests.Q10578_TheSoulOfASword.Q10578_TheSoulOfASword;
import quests.Q10579_ContainingTheAttributePower.Q10579_ContainingTheAttributePower;
import quests.Q10589_WhereFatesIntersect.Q10589_WhereFatesIntersect;
import quests.Q10590_ReawakenedFate.Q10590_ReawakenedFate;
import quests.Q10591_NobleMaterial.Q10591_NobleMaterial;
import quests.Q10594_FergasonsScheme.Q10594_FergasonsScheme;
import quests.Q10595_TheDimensionalWarpPart8.Q10595_TheDimensionalWarpPart8;
import quests.Q10596_TheDimensionalWarpPart9.Q10596_TheDimensionalWarpPart9;
import quests.Q10597_EscapeToTheShadowOfTheMotherTree.Q10597_EscapeToTheShadowOfTheMotherTree;
import quests.Q10598_WithAllYourMight.Q10598_WithAllYourMight;
import quests.Q10599_ThreadOfFateHangingOnTheMotherTree.Q10599_ThreadOfFateHangingOnTheMotherTree;
import quests.Q10658_MakkumInTheDimension.Q10658_MakkumInTheDimension;
import quests.Q10673_ValentinesDayLucysReply.Q10673_ValentinesDayLucysReply;
import quests.Q10701_TheRoadToDestruction.Q10701_TheRoadToDestruction;
import quests.Q10702_TheRoadToInfinity.Q10702_TheRoadToInfinity;
import quests.Q10748_MysteriousSuggestion1.Q10748_MysteriousSuggestion1;
import quests.Q10749_MysteriousSuggestion2.Q10749_MysteriousSuggestion2;
import quests.Q10801_TheDimensionalWarpPart1.Q10801_TheDimensionalWarpPart1;
import quests.Q10802_TheDimensionalWarpPart2.Q10802_TheDimensionalWarpPart2;
import quests.Q10803_TheDimensionalWarpPart3.Q10803_TheDimensionalWarpPart3;
import quests.Q10804_TheDimensionalWarpPart4.Q10804_TheDimensionalWarpPart4;
import quests.Q10805_TheDimensionalWarpPart5.Q10805_TheDimensionalWarpPart5;
import quests.Q10806_TheDimensionalWarpPart6.Q10806_TheDimensionalWarpPart6;
import quests.Q10807_TheDimensionalWarpPart7.Q10807_TheDimensionalWarpPart7;
import quests.Q10811_ExaltedOneWhoFacesTheLimit.Q10811_ExaltedOneWhoFacesTheLimit;
import quests.Q10812_FacingSadness.Q10812_FacingSadness;
import quests.Q10813_ForGlory.Q10813_ForGlory;
import quests.Q10814_BefittingOfTheStatus.Q10814_BefittingOfTheStatus;
import quests.Q10815_StepUp.Q10815_StepUp;
import quests.Q10817_ExaltedOneWhoOvercomesTheLimit.Q10817_ExaltedOneWhoOvercomesTheLimit;
import quests.Q10818_ConfrontingAGiantMonster.Q10818_ConfrontingAGiantMonster;
import quests.Q10819_ForHonor.Q10819_ForHonor;
import quests.Q10820_RelationshipsBefittingOfTheStatus.Q10820_RelationshipsBefittingOfTheStatus;
import quests.Q10821_HelpingOthers.Q10821_HelpingOthers;
import quests.Q10823_ExaltedOneWhoShattersTheLimit.Q10823_ExaltedOneWhoShattersTheLimit;
import quests.Q10824_ConfrontingTheGreatestDanger.Q10824_ConfrontingTheGreatestDanger;
import quests.Q10825_ForVictory.Q10825_ForVictory;
import quests.Q10826_LuckBefittingOfTheStatus.Q10826_LuckBefittingOfTheStatus;
import quests.Q10827_StepUpToLead.Q10827_StepUpToLead;
import quests.Q10829_InSearchOfTheCause.Q10829_InSearchOfTheCause;
import quests.Q10830_TheLostGardenOfSpirits.Q10830_TheLostGardenOfSpirits;
import quests.Q10831_UnbelievableSight.Q10831_UnbelievableSight;
import quests.Q10832_EnergyOfSadnessAndAnger.Q10832_EnergyOfSadnessAndAnger;
import quests.Q10833_PutTheQueenOfSpiritsToSleep.Q10833_PutTheQueenOfSpiritsToSleep;
import quests.Q10836_DisappearedClanMember.Q10836_DisappearedClanMember;
import quests.Q10837_LookingForTheBlackbirdClanMember.Q10837_LookingForTheBlackbirdClanMember;
import quests.Q10838_TheReasonForNotBeingAbleToGetOut.Q10838_TheReasonForNotBeingAbleToGetOut;
import quests.Q10839_BlackbirdsNameValue.Q10839_BlackbirdsNameValue;
import quests.Q10840_TimeToRecover.Q10840_TimeToRecover;
import quests.Q10843_AnomalyInTheEnchantedValley.Q10843_AnomalyInTheEnchantedValley;
import quests.Q10844_BloodyBattleSeizingSupplies.Q10844_BloodyBattleSeizingSupplies;
import quests.Q10845_BloodyBattleRescueTheSmiths.Q10845_BloodyBattleRescueTheSmiths;
import quests.Q10846_BloodyBattleMeetingTheCommander.Q10846_BloodyBattleMeetingTheCommander;
import quests.Q10848_TrialsBeforeTheBattle.Q10848_TrialsBeforeTheBattle;
import quests.Q10849_TrialsForAdaptation.Q10849_TrialsForAdaptation;
import quests.Q10851_ElvenBotany.Q10851_ElvenBotany;
import quests.Q10852_TheMotherTreeRevivalProject.Q10852_TheMotherTreeRevivalProject;
import quests.Q10853_ToWeakenTheGiants.Q10853_ToWeakenTheGiants;
import quests.Q10854_ToSeizeTheFortress.Q10854_ToSeizeTheFortress;
import quests.Q10856_SuperionAppears.Q10856_SuperionAppears;
import quests.Q10857_SecretTeleport.Q10857_SecretTeleport;
import quests.Q10873_ExaltedReachingAnotherLevel.Q10873_ExaltedReachingAnotherLevel;
import quests.Q10874_AgainstTheNewEnemy.Q10874_AgainstTheNewEnemy;
import quests.Q10875_ForReputation.Q10875_ForReputation;
import quests.Q10876_LeadersGrace.Q10876_LeadersGrace;
import quests.Q10877_BreakThroughCrisis.Q10877_BreakThroughCrisis;
import quests.Q10879_ExaltedGuideToPower.Q10879_ExaltedGuideToPower;
import quests.Q10880_TheLastOneStanding.Q10880_TheLastOneStanding;
import quests.Q10881_ForThePride.Q10881_ForThePride;
import quests.Q10882_VictoryCollection.Q10882_VictoryCollection;
import quests.Q10883_ImmortalHonor.Q10883_ImmortalHonor;
import quests.Q10885_SaviorsPathDiscovery.Q10885_SaviorsPathDiscovery;
import quests.Q10886_SaviorsPathSearchTheRefinery.Q10886_SaviorsPathSearchTheRefinery;
import quests.Q10887_SaviorsPathDemonsAndAtelia.Q10887_SaviorsPathDemonsAndAtelia;
import quests.Q10888_SaviorsPathDefeatTheEmbryo.Q10888_SaviorsPathDefeatTheEmbryo;
import quests.Q10889_SaviorsPathFallenEmperorsThrone.Q10889_SaviorsPathFallenEmperorsThrone;
import quests.Q10890_SaviorsPathFallOfEtina.Q10890_SaviorsPathFallOfEtina;
import quests.Q10891_AtANewPlace.Q10891_AtANewPlace;
import quests.Q10892_RevengeOneStepAtATime.Q10892_RevengeOneStepAtATime;
import quests.Q10893_EndOfTwistedFate.Q10893_EndOfTwistedFate;
import quests.Q10896_VisitTheAdventureGuild.Q10896_VisitTheAdventureGuild;
import quests.Q10897_ShowYourAbility.Q10897_ShowYourAbility;
import quests.Q10898_TowardAGoal.Q10898_TowardAGoal;
import quests.Q10899_VeteranAdventurer.Q10899_VeteranAdventurer;
import quests.Q10900_PathToStrength.Q10900_PathToStrength;
import quests.Q10901_AModelAdventurer.Q10901_AModelAdventurer;
import quests.Q11025_PathOfDestinyProving.Q11025_PathOfDestinyProving;
import quests.Q11026_PathOfDestinyConviction.Q11026_PathOfDestinyConviction;
import quests.Q11027_PathOfDestinyOvercome.Q11027_PathOfDestinyOvercome;
import quests.Q11028_WindOfDestinyEncounter.Q11028_WindOfDestinyEncounter;
import quests.Q11029_WindOfDestinyPromise.Q11029_WindOfDestinyPromise;
import quests.Q11030_WindOfDestinyChoice.Q11030_WindOfDestinyChoice;
import quests.Q11031_TrainingBeginsNow.Q11031_TrainingBeginsNow;
import quests.Q11032_CurseOfUndying.Q11032_CurseOfUndying;
import quests.Q11033_AntidoteIngredients.Q11033_AntidoteIngredients;
import quests.Q11034_ResurrectedOne.Q11034_ResurrectedOne;
import quests.Q11035_DeathlyMischief.Q11035_DeathlyMischief;
import quests.Q11036_ChangedSpirits.Q11036_ChangedSpirits;
import quests.Q11037_WhyAreTheRatelHere.Q11037_WhyAreTheRatelHere;
import quests.Q11038_GrowlersTurnedViolent.Q11038_GrowlersTurnedViolent;
import quests.Q11039_CommunicationBreakdown.Q11039_CommunicationBreakdown;
import quests.Q11040_AttackOfTheEnragedForest.Q11040_AttackOfTheEnragedForest;
import quests.Q11041_CheckOutTheSituation.Q11041_CheckOutTheSituation;
import quests.Q11042_SuspiciousMovements.Q11042_SuspiciousMovements;
import quests.Q11043_SomeonesTrace.Q11043_SomeonesTrace;
import quests.Q11044_KetraOrcs.Q11044_KetraOrcs;
import quests.Q11045_TheyMustBeUpToSomething.Q11045_TheyMustBeUpToSomething;
import quests.Q11046_PrayingForSafety.Q11046_PrayingForSafety;
import quests.custom.Q00529_RegularBarrierMaintenance.Q00529_RegularBarrierMaintenance;
import quests.custom.Q00560_HowToOvercomeFear.Q00560_HowToOvercomeFear;
import quests.custom.Q00683_AdventOfKrofinSubspecies.Q00683_AdventOfKrofinSubspecies;
import quests.custom.Q00684_DisturbedFields.Q00684_DisturbedFields;
import quests.custom.Q10529_IvoryTowersResearchFloatingSeaJournal.Q10529_IvoryTowersResearchFloatingSeaJournal;
import quests.not_done.Q00282_ADayOfKindnessAndCaring;
import quests.not_done.Q01900_StormIsleSecretSpot;

/**
 * @author NosBit, Mobius
 */
public class QuestMasterHandler
{
	private static final Logger LOGGER = Logger.getLogger(QuestMasterHandler.class.getName());
	
	private static final Class<?>[] QUESTS =
	{
		Q00032_AnObviousLie.class,
		Q00033_MakeAPairOfDressShoes.class,
		Q00034_InSearchOfCloth.class,
		Q00035_FindGlitteringJewelry.class,
		Q00036_MakeASewingKit.class,
		Q00037_MakeFormalWear.class,
		Q00040_ASpecialOrder.class,
		Q00115_TheOtherSideOfTruth.class,
		Q00119_LastImperialPrince.class,
		Q00282_ADayOfKindnessAndCaring.class, // TODO: Not done.
		Q00337_AudienceWithTheLandDragon.class,
		Q00452_FindingtheLostSoldiers.class,
		Q00453_NotStrongEnoughAlone.class,
		Q00454_CompletelyLost.class,
		Q00459_TheVillainOfTheUndergroundMineTeredor.class,
		Q00460_PreciousResearchMaterial.class,
		Q00465_WeAreFriends.class,
		Q00466_PlacingMySmallPower.class,
		Q00468_BeLostInTheMysteriousScent.class,
		Q00469_SuspiciousGardener.class,
		Q00471_BreakingThroughTheEmeraldSquare.class,
		Q00472_ChallengeSteamCorridor.class,
		Q00473_InTheCoralGarden.class,
		Q00493_KickingOutUnwelcomeGuests.class,
		Q00494_IncarnationOfGreedZellakaGroup.class,
		Q00495_IncarnationOfJealousyPellineGroup.class,
		Q00496_IncarnationOfGluttonyKaliosGroup.class,
		Q00497_IncarnationOfGreedZellakaSolo.class,
		Q00498_IncarnationOfJealousyPellineSolo.class,
		Q00499_IncarnationOfGluttonyKaliosSolo.class,
		Q00500_BrothersBoundInChains.class,
		Q00504_CompetitionForTheBanditStronghold.class,
		Q00511_AwlUnderFoot.class,
		Q00512_BladeUnderFoot.class,
		Q00513_RequestFromTheRedLibraGuildFieldOfSilence.class,
		Q00514_RequestFromTheRedLibraGuildFieldOfWhispers.class,
		Q00515_RedLibraRequestPlainsOfTheLizardmen.class,
		Q00516_RedLibraRequestSelMahumTrainingGrounds.class,
		Q00517_RedLibraRequestAlligatorIsland.class,
		Q00518_RedLibraRequestTanorCanyon.class,
		Q00519_RequestFromTheRedLibraGuildIvoryTowerCrater.class,
		Q00520_RequestFromTheRedLibraGuildBrekasStronghold.class,
		Q00521_RequestFromTheRedLibraGuildIsleOfPrayer.class,
		Q00525_SnowsPleaAltarOfEvil.class,
		Q00526_SnowsPleaFairySettlement.class,
		Q00527_SnowsPleaIsleOfSouls.class,
		Q00528_SnowsPleaSealOfShilen.class,
		Q00529_RegularBarrierMaintenance.class, // FIXME: Custom.
		Q00530_SnowsPleaRaidersCrossroads.class,
		Q00531_SnowsPleaSilentValley.class,
		Q00532_SnowsPleaHellbound.class,
		Q00533_SnowsPleaEnchantedValley.class,
		Q00534_SnowsPleaGiantsCave.class,
		Q00535_SnowsPleaGardenOfSpirits.class,
		Q00536_SnowsPleaAteliaFortress.class,
		Q00537_SnowsPleaSuperion.class,
		Q00538_SnowsPleaShadowOfTheMotherTree.class,
		Q00539_SnowsPleaAteliaRefinery.class,
		Q00540_SnowsPleaSeaOfSpores.class,
		Q00541_SnowsPleaFieldOfSilence.class,
		Q00542_SnowsPleaFieldOfWhispers.class,
		Q00543_SnowsPleaKartiasLabyrinth.class,
		Q00544_SnowsPleaCrystalPrisonBaylor.class,
		Q00545_SnowsPleaNightmareKamaloka.class,
		Q00546_SnowsPleaEmbryoCommandPost.class,
		Q00547_SnowsPleaAltarOfShilen.class,
		Q00548_SnowsPleaFallenEmperorsThrone.class,
		Q00549_SnowsPleaFallOfEtina.class,
		Q00550_SnowsPleaKrofinsNest.class,
		Q00551_OlympiadStarter.class,
		Q00553_OlympiadUndefeated.class,
		Q00555_RedLibraRequestAteliaRefinery.class,
		Q00556_RedLibraRequestFallenEmperorsThrone.class,
		Q00557_RedLibraRequestFallOfEtina.class,
		Q00558_RequestFromTheRedLibraGuildSeaOfSpores.class,
		Q00559_RequestFromTheRedLibraGuildKrofinsNest.class,
		Q00560_HowToOvercomeFear.class, // FIXME: Custom.
		Q00561_BasicMissionHarnakUndergroundRuins.class,
		Q00564_BasicMissionKartiasLabyrinthSolo.class,
		Q00567_BasicMissionIsleOfSouls.class,
		Q00568_SpecialMissionNornilsCave.class,
		Q00569_BasicMissionSealOfShilen.class,
		Q00570_SpecialMissionKartiasLabyrinthParty.class,
		Q00571_SpecialMissionProofOfUnityFieldRaid.class,
		Q00572_SpecialMissionProofOfCourageFieldRaid.class,
		Q00573_SpecialMissionProofOfStrengthFieldRaid.class,
		Q00574_SpecialMissionNornilsGarden.class,
		Q00576_SpecialMissionDefeatSpezion.class,
		Q00577_BasicMissionSilentValley.class,
		Q00578_BasicMissionCemetery.class,
		Q00580_BeyondTheMemories.class,
		Q00585_CantGoAgainstTheTime.class,
		Q00586_MutatedCreatures.class,
		Q00587_MoreAggressiveOperation.class,
		Q00588_HeadOnCrash.class,
		Q00589_ASecretChange.class,
		Q00590_ToEachTheirOwn.class,
		Q00591_GreatAmbitions.class,
		Q00592_SnowsPleaMonstersFromThreeAreas.class,
		Q00593_BasicMissionPaganTemple.class,
		Q00594_BasicMissionDimensionalRift.class,
		Q00595_SpecialMissionRaidersCrossroads.class,
		Q00596_SpecialMissionDefeatBaylor.class,
		Q00599_DemonsAndDimensionalEnergy.class,
		Q00600_KeyToTheRefiningProcess.class,
		Q00620_FourGoblets.class,
		Q00655_AGrandPlanForTamingWildBeasts.class,
		Q00665_BasicTrainingForHunterGuildMember.class,
		Q00666_HunterGuildMembersKnowledge.class,
		Q00668_ABattleWithTheGiants.class,
		Q00669_DesperateFightWithTheDragons.class,
		Q00670_DefeatingTheLordOfSeed.class,
		Q00671_PathToFindingThePast.class,
		Q00672_ArchenemyEmbryo.class,
		Q00673_BelethAmbition.class,
		Q00674_ChangesInTheShadowOfTheMotherTree.class,
		Q00675_WhatTheThreadOfThePastShows.class,
		Q00682_TheStrongInTheClosedSpace.class,
		Q00683_AdventOfKrofinSubspecies.class, // FIXME: Custom.
		Q00684_DisturbedFields.class, // FIXME: Custom.
		Q00708_AttackNeutralizeEmbryo1.class,
		Q00709_AttackNeutralizeEmbryo2.class,
		Q00710_AttackNeutralizeEmbryo3.class,
		Q00711_DefenseAllOutBattle1.class,
		Q00712_DefenseAllOutBattle2.class,
		Q00714_SupportInstallingDefenseBattery1.class,
		Q00726_LightWithinTheDarkness.class,
		Q00727_HopeWithinTheDarkness.class,
		Q00732_RedLibrasRequestKartiasLabyrinth.class,
		Q00733_RedLibrasRequestCrystalPrisonBaylor.class,
		Q00734_RedLibraRequestNightmareKamaloka.class,
		Q00735_RedLibraRequestEmbryoCommandPost.class,
		Q00736_RedLibraRequestAltarOfShilen.class,
		Q00737_ASwordHiddenInASmile.class,
		Q00738_DimensionalExplorationOfTheUnworldlyVisitors.class,
		Q00743_AtTheAltarOfOblivion.class,
		Q00749_TiesWithTheGuardians.class,
		Q00752_UncoverTheSecret.class,
		Q00753_ReactingToACrisis.class,
		Q00754_AssistingTheRebelForces.class,
		Q00755_InNeedOfPetras.class,
		Q00756_TopQualityPetra.class,
		Q00757_TriolsMovement.class,
		Q00758_TheFallenKingsMen.class,
		Q00759_TheDwarvenNightmareContinues.class,
		Q00760_BlockTheExit.class,
		Q00773_ToCalmTheFlood.class,
		Q00774_DreamingOfPeace.class,
		Q00775_RetrievingTheChaosFragment.class,
		Q00776_SlayDarkLordEkimus.class,
		Q00777_SlayDarkLordTiat.class,
		Q00778_OperationRoaringFlame.class,
		Q00779_UtilizeTheDarknessSeedOfDestruction.class,
		Q00780_UtilizeTheDarknessSeedOfInfinity.class,
		Q00781_UtilizeTheDarknessSeedOfAnnihilation.class,
		Q00782_UtilizeTheDarknessSeedOfHellfire.class,
		Q00783_VestigeOfTheMagicPower.class,
		Q00790_ObtainingFerinsTrust.class,
		Q00792_TheSuperionGiants.class,
		Q00816_PlansToRepairTheStronghold.class,
		Q00823_DisappearedRaceNewFairy.class,
		Q00824_AttackTheCommandPost.class,
		Q00826_InSearchOfTheSecretWeapon.class,
		Q00827_EinhasadsOrder.class,
		Q00828_EvasBlessing.class,
		Q00829_MaphrsSalvation.class,
		Q00830_TheWayOfTheGiantsPawn.class,
		Q00831_SayhasScheme.class,
		Q00833_DevilsTreasureTauti.class,
		Q00834_AgainstDragonclaw.class,
		Q00835_PitiableMelisa.class,
		Q00836_RequestFromTheBlackbirdClan.class,
		Q00837_RequestFromTheGiantTrackers.class,
		Q00838_RequestFromTheMotherTreeGuardians.class,
		Q00839_RequestFromTheUnworldlyVisitors.class,
		Q00840_RequestFromTheKingdomsRoyalGuard.class,
		Q00842_CaptiveDemons.class,
		Q00843_GiantEvolutionControl.class,
		Q00844_GiantsTreasure.class,
		Q00845_SabotageTheEmbryoSupplies.class,
		Q00846_BuildingUpStrength.class,
		Q00861_KainsChoice.class,
		Q00863_RedLibraRequestShadowOfTheMotherTree.class,
		Q00901_HowLavasaurusesAreMade.class,
		Q00903_TheCallOfAntharas.class,
		Q00905_RefinedDragonBlood.class,
		Q00906_TheCallOfValakas.class,
		Q00915_RedLibraRequestEnchantedValley.class,
		Q00916_RedLibraRequestGiantsCave.class,
		Q00917_RedLibraRequestGardenOfSpirits.class,
		Q00918_RedLibraRequestAteliaFortress.class,
		Q00919_RedLibraRequestSuperion.class,
		Q00923_ShinedustExtraction.class,
		Q00924_GiantOfTheRestorationRoom.class,
		Q00926_30DaySearchOperation.class,
		Q00928_100DaySubjugationOperation.class,
		Q00929_SeekerRescue.class,
		Q00930_DisparagingThePhantoms.class,
		Q00931_MemoriesOfTheWind.class,
		Q00932_SayhasEnergy.class,
		Q00937_ToReviveTheFishingGuild.class,
		Q00938_TheFishermansOtherHobby.class,
		Q00985_AdventureGuildsSpecialRequestLv1.class,
		Q00986_AdventureGuildsSpecialRequestLv2.class,
		Q00987_AdventureGuildsSpecialRequestLv3.class,
		Q00988_AdventureGuildsSpecialRequestLv4.class,
		Q00989_AdventureGuildsSpecialRequestLv5.class,
		Q01900_StormIsleSecretSpot.class, // TODO: Not done.
		Q10282_ToTheSeedOfAnnihilation.class,
		Q01901_StormIsleFurtiveDeal.class,
		Q10283_RequestOfIceMerchant.class,
		Q10284_AcquisitionOfDivineSword.class,
		Q10285_MeetingSirra.class,
		Q10286_ReunionWithSirra.class,
		Q10287_StoryOfThoseLeft.class,
		Q10297_GrandOpeningComeToOurPub.class,
		Q10298_WastelandQueen.class,
		Q10303_CrossroadsBetweenLightAndDarkness.class,
		Q10317_OrbisWitch.class,
		Q10318_DecayingDarkness.class,
		Q10355_BlacksmithsSoul1.class,
		Q10356_BlacksmithsSoul2.class,
		Q10373_ExploringTheDimensionSealingTheDimension.class,
		Q10381_ToTheSeedOfHellfire.class,
		Q10383_FergasonsOffer.class,
		Q10386_MysteriousJourney.class,
		Q10387_SoullessOne.class,
		Q10388_ConspiracyBehindDoor.class,
		Q10389_TheVoiceOfAuthority.class,
		Q10418_TheImmortalPirateKing.class,
		Q10423_EmbryoStrongholdRaid.class,
		Q10445_AnImpendingThreat.class,
		Q10446_HitAndRun.class,
		Q10447_TimingIsEverything.class,
		Q10450_ADarkAmbition.class,
		Q10454_FinalEmbryoApostle.class,
		Q10455_ElikiasLetter.class,
		Q10457_KefensisIllusion.class,
		Q10459_ASickAmbition.class,
		Q10501_ZakenEmbroideredSoulCloak.class,
		Q10502_FreyaEmbroideredSoulCloak.class,
		Q10503_FrintezzaEmbroideredSoulCloak.class,
		Q10514_NewPathToGlory.class,
		Q10515_NewWayForPride.class,
		Q10516_UnveiledFafurionTemple.class,
		Q10517_FafurionsMinions.class,
		Q10518_SucceedingThePriestess.class,
		Q10519_ControllingYourTemper.class,
		Q10520_TempleGuardians.class,
		Q10529_IvoryTowersResearchFloatingSeaJournal.class, // FIXME: Custom.
		Q10533_OrfensAmbition.class,
		Q10535_BlacksmithsSoul3.class,
		Q10537_KamaelDisarray.class,
		Q10538_GiantsEvolution.class,
		Q10539_EnergySupplyCutoffPlan.class,
		Q10540_ThwartingMimirsPlan.class,
		Q10554_ThisIsForYou.class,
		Q10555_ChargeTowardAntharas.class,
		Q10556_ForgottenPowerStartOfFate.class,
		Q10557_NewPowerWindsOfFate.class,
		Q10558_HiddenInChaos.class,
		Q10559_OnwardToTheLeader.class,
		Q10563_ControlOfPower.class,
		Q10564_ConfirmGrowth.class,
		Q10565_ImpossibleIsNothing.class,
		Q10566_BestChoice.class,
		Q10567_SpecialMissionNornilsGarden.class,
		Q10568_KamaelsTechnologicalAdvancement.class,
		Q10569_DeclarationOfWar.class,
		Q10570_HurrahForKamaelsIndependence.class,
		Q10571_StrategicReconciliation.class,
		Q10572_ToExpelTheEmbryosForces.class,
		Q10575_LetsGoFishing.class,
		Q10576_GlitteringWeapons.class,
		Q10577_TemperARustingBlade.class,
		Q10578_TheSoulOfASword.class,
		Q10579_ContainingTheAttributePower.class,
		Q10589_WhereFatesIntersect.class,
		Q10590_ReawakenedFate.class,
		Q10591_NobleMaterial.class,
		Q10594_FergasonsScheme.class,
		Q10595_TheDimensionalWarpPart8.class,
		Q10596_TheDimensionalWarpPart9.class,
		Q10597_EscapeToTheShadowOfTheMotherTree.class,
		Q10598_WithAllYourMight.class,
		Q10599_ThreadOfFateHangingOnTheMotherTree.class,
		Q10658_MakkumInTheDimension.class,
		Q10673_ValentinesDayLucysReply.class,
		Q10701_TheRoadToDestruction.class,
		Q10702_TheRoadToInfinity.class,
		Q10748_MysteriousSuggestion1.class,
		Q10749_MysteriousSuggestion2.class,
		Q10801_TheDimensionalWarpPart1.class,
		Q10802_TheDimensionalWarpPart2.class,
		Q10803_TheDimensionalWarpPart3.class,
		Q10804_TheDimensionalWarpPart4.class,
		Q10805_TheDimensionalWarpPart5.class,
		Q10806_TheDimensionalWarpPart6.class,
		Q10807_TheDimensionalWarpPart7.class,
		Q10811_ExaltedOneWhoFacesTheLimit.class,
		Q10812_FacingSadness.class,
		Q10813_ForGlory.class,
		Q10814_BefittingOfTheStatus.class,
		Q10815_StepUp.class,
		Q10817_ExaltedOneWhoOvercomesTheLimit.class,
		Q10818_ConfrontingAGiantMonster.class,
		Q10819_ForHonor.class,
		Q10820_RelationshipsBefittingOfTheStatus.class,
		Q10821_HelpingOthers.class,
		Q10823_ExaltedOneWhoShattersTheLimit.class,
		Q10824_ConfrontingTheGreatestDanger.class,
		Q10825_ForVictory.class,
		Q10826_LuckBefittingOfTheStatus.class,
		Q10827_StepUpToLead.class,
		Q10829_InSearchOfTheCause.class,
		Q10830_TheLostGardenOfSpirits.class,
		Q10831_UnbelievableSight.class,
		Q10832_EnergyOfSadnessAndAnger.class,
		Q10833_PutTheQueenOfSpiritsToSleep.class,
		Q10836_DisappearedClanMember.class,
		Q10837_LookingForTheBlackbirdClanMember.class,
		Q10838_TheReasonForNotBeingAbleToGetOut.class,
		Q10839_BlackbirdsNameValue.class,
		Q10840_TimeToRecover.class,
		Q10843_AnomalyInTheEnchantedValley.class,
		Q10844_BloodyBattleSeizingSupplies.class,
		Q10845_BloodyBattleRescueTheSmiths.class,
		Q10846_BloodyBattleMeetingTheCommander.class,
		Q10848_TrialsBeforeTheBattle.class,
		Q10849_TrialsForAdaptation.class,
		Q10851_ElvenBotany.class,
		Q10852_TheMotherTreeRevivalProject.class,
		Q10853_ToWeakenTheGiants.class,
		Q10854_ToSeizeTheFortress.class,
		Q10856_SuperionAppears.class,
		Q10857_SecretTeleport.class,
		Q10873_ExaltedReachingAnotherLevel.class,
		Q10874_AgainstTheNewEnemy.class,
		Q10875_ForReputation.class,
		Q10876_LeadersGrace.class,
		Q10877_BreakThroughCrisis.class,
		Q10879_ExaltedGuideToPower.class,
		Q10880_TheLastOneStanding.class,
		Q10881_ForThePride.class,
		Q10882_VictoryCollection.class,
		Q10883_ImmortalHonor.class,
		Q10885_SaviorsPathDiscovery.class,
		Q10886_SaviorsPathSearchTheRefinery.class,
		Q10887_SaviorsPathDemonsAndAtelia.class,
		Q10888_SaviorsPathDefeatTheEmbryo.class,
		Q10889_SaviorsPathFallenEmperorsThrone.class,
		Q10890_SaviorsPathFallOfEtina.class,
		Q10891_AtANewPlace.class,
		Q10892_RevengeOneStepAtATime.class,
		Q10893_EndOfTwistedFate.class,
		Q10896_VisitTheAdventureGuild.class,
		Q10897_ShowYourAbility.class,
		Q10898_TowardAGoal.class,
		Q10899_VeteranAdventurer.class,
		Q10900_PathToStrength.class,
		Q10901_AModelAdventurer.class,
		Q11025_PathOfDestinyProving.class,
		Q11026_PathOfDestinyConviction.class,
		Q11027_PathOfDestinyOvercome.class,
		Q11028_WindOfDestinyEncounter.class,
		Q11029_WindOfDestinyPromise.class,
		Q11030_WindOfDestinyChoice.class,
		Q11031_TrainingBeginsNow.class,
		Q11032_CurseOfUndying.class,
		Q11033_AntidoteIngredients.class,
		Q11034_ResurrectedOne.class,
		Q11035_DeathlyMischief.class,
		Q11036_ChangedSpirits.class,
		Q11037_WhyAreTheRatelHere.class,
		Q11038_GrowlersTurnedViolent.class,
		Q11039_CommunicationBreakdown.class,
		Q11040_AttackOfTheEnragedForest.class,
		Q11041_CheckOutTheSituation.class,
		Q11042_SuspiciousMovements.class,
		Q11043_SomeonesTrace.class,
		Q11044_KetraOrcs.class,
		Q11045_TheyMustBeUpToSomething.class,
		Q11046_PrayingForSafety.class,
	};
	
	public static void main(String[] args)
	{
		for (Class<?> quest : QUESTS)
		{
			try
			{
				quest.getDeclaredConstructor().newInstance();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, QuestMasterHandler.class.getSimpleName() + ": Failed loading " + quest.getSimpleName() + ":", e);
			}
		}
	}
}
