/*
 * Copyright (C) 2025 The MegaMek Team. All Rights Reserved.
 *
 * This file is part of MegaMekLab.
 *
 * MegaMekLab is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License (GPL),
 * version 3 or (at your option) any later version,
 * as published by the Free Software Foundation.
 *
 * MegaMekLab is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty
 * of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * A copy of the GPL should have been included with this project;
 * if not, see <https://www.gnu.org/licenses/>.
 *
 * NOTICE: The MegaMek organization is a non-profit group of volunteers
 * creating free software for the BattleTech community.
 *
 * MechWarrior, BattleMech, `Mech and AeroTech are registered trademarks
 * of The Topps Company, Inc. All Rights Reserved.
 *
 * Catalyst Game Labs and the Catalyst Game Labs logo are trademarks of
 * InMediaRes Productions, LLC.
 *
 * MechWarrior Copyright Microsoft Corporation. MegaMek was created under
 * Microsoft's "Game Content Usage Rules"
 * <https://www.xbox.com/en-US/developers/rules> and it is not endorsed by or
 * affiliated with Microsoft.
 */

package megameklab.ui.generalUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.awt.event.FocusEvent;
import java.io.InputStream;
import java.util.Arrays;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JTextField;

import megamek.common.TechConstants;
import megamek.common.enums.TechBase;
import megamek.common.loaders.BLKFile;
import megamek.common.loaders.BLKTankFile;
import megamek.common.loaders.EntityLoadingException;
import megamek.common.loaders.EntitySavingException;
import megamek.common.loaders.MekFileParser;
import megamek.common.units.Entity;
import megameklab.testing.util.InitializeTypes;
import megameklab.ui.listeners.BuildListener;
import megameklab.util.CConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(value = InitializeTypes.class)
class BasicInfoViewTest {

    @BeforeEach
    void setUp() {
    }

    @AfterEach
    void tearDown() {
    }

    private Entity loadEntity(String filename) throws EntityLoadingException {
        // Filenames must be preceded with a slash to load from the testresources path
        String resourcesPath = "/ui/generalUnit/BasicInfoViewTest/";
        String path = resourcesPath + filename;
        InputStream is = getClass().getResourceAsStream(path);
        assertNotNull(is);
        return new MekFileParser(is, filename).getEntity();
    }

    @Test
    void testSetTechAdvancementFromEarlyISUnofficial() throws EntityLoadingException, EntitySavingException {
        String fileName = "Puma Assault Tank PAT-001.blk";
        Entity te = loadEntity(fileName);

        // Confirm expected Tech Base (IS) and Tech Level (Simple Intro)
        TechBase techBase = te.getTechBase();
        int techLevel = te.getTechLevel();
        assertEquals(TechBase.IS, techBase);
        assertEquals(TechConstants.T_SIMPLE_INTRO, techLevel);

        // Update Tech Level
        te.setTechLevel(TechConstants.T_IS_UNOFFICIAL);

        // Convert test entity to BLK block and back to a new entity using BLKFile conversion
        BLKTankFile blkTankFile = new BLKTankFile(BLKFile.getBlock(te));
        Entity newTE = blkTankFile.getEntity();

        // Confirm values were saved correctly
        techBase = newTE.getTechBase();
        techLevel = newTE.getTechLevel();
        // Confirm expected Tech Base (IS) and Tech Level (IS Unofficial)
        assertEquals(TechBase.IS, techBase);
        assertEquals(TechConstants.T_IS_UNOFFICIAL, techLevel);
        assertFalse(newTE.isClan());
    }

    @Test
    void editsOnlyTheCurrentMasterUnitListId() throws EntityLoadingException {
        Entity unit = loadEntity("Puma Assault Tank PAT-001.blk");
        int legacyId = unit.getMulId();
        unit.setMul2Id("002JQKJ7MB");
        BasicInfoView view = new BasicInfoView(Entity.getMixedTechAdvancement());
        view.setFromEntity(unit);
        BuildListener listener = mock(BuildListener.class);
        view.addListener(listener);
        JTextField field = Arrays.stream(view.getComponents())
              .filter(Box.class::isInstance)
              .flatMap(box -> Arrays.stream(((Box) box).getComponents()))
              .filter(JTextField.class::isInstance)
              .map(JTextField.class::cast)
              .filter(text -> text.getText().equals("002JQKJ7MB"))
              .findFirst().orElseThrow();

        field.setText(" RH6GF7K36W ");
        view.focusLost(new FocusEvent(field, FocusEvent.FOCUS_LOST));
        verify(listener).mul2IdChanged("RH6GF7K36W");
        field.setText("");
        view.focusLost(new FocusEvent(field, FocusEvent.FOCUS_LOST));
        verify(listener).mul2IdChanged("");
        assertEquals(legacyId, unit.getMulId());
    }

    @Test
    void battlefieldSupportToggleRefreshesSummary() {
        BasicInfoView view = new BasicInfoView(Entity.getMixedTechAdvancement());
        BuildListener listener = mock(BuildListener.class);
        view.addListener(listener);
        JCheckBox toggle = Arrays.stream(view.getComponents())
              .filter(JCheckBox.class::isInstance)
              .map(JCheckBox.class::cast)
              .findFirst()
              .orElseThrow();

        toggle.doClick();

        verify(listener).battlefieldSupportAssetToggled(true);
        verify(listener).refreshSummary();
    }

    @Nested
    class GameYearOverride {
        private String savedUseYear;
        private String savedYear;
        private BasicInfoView view;

        @BeforeEach
        void setUp() {
            savedUseYear = CConfig.getParam(CConfig.TECH_USE_YEAR);
            savedYear = CConfig.getParam(CConfig.TECH_YEAR);
            CConfig.setParam(CConfig.TECH_USE_YEAR, Boolean.toString(true));
            CConfig.setParam(CConfig.TECH_YEAR, "3050");
            view = new BasicInfoView(Entity.getMixedTechAdvancement());
            view.setYear(3025);
        }

        @AfterEach
        void tearDown() {
            CConfig.setParam(CConfig.TECH_USE_YEAR, savedUseYear);
            CConfig.setParam(CConfig.TECH_YEAR, savedYear);
        }

        @Test
        void overrideTakesPrecedenceOverConfig() {
            view.setGameYearOverride(3100);

            assertEquals(3100, view.getGameYear());
        }

        @Test
        void overrideIsClampedToIntroYear() {
            view.setGameYearOverride(2900);

            assertEquals(3025, view.getGameYear());
        }

        @Test
        void maxValueOverrideIsPreserved() {
            view.setGameYearOverride(Integer.MAX_VALUE);

            assertEquals(Integer.MAX_VALUE, view.getGameYear());
        }

        @ParameterizedTest
        @ValueSource(ints = { 0, -1 })
        void nonPositiveOverrideRestoresConfiguredYear(int clearValue) {
            view.setGameYearOverride(3100);
            view.setGameYearOverride(clearValue);

            assertEquals(3050, view.getGameYear());
        }
    }
}
