/*
 * Copyright (C) 2026 The MegaMek Team. All Rights Reserved.
 *
 * This file is part of MegaMekLab.
 */
package megameklab.ui.battlefieldSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

import megamek.common.battlefieldSupport.BFSAssetType;
import megamek.common.battlefieldSupport.BFSSpecial;
import megamek.common.battlefieldSupport.BFSSpecialType;
import megamek.common.battlefieldSupport.BattlefieldSupportAsset;
import megamek.common.util.ImageUtil;
import megamek.common.verifier.TestAsset;
import megameklab.testing.util.InitializeTypes;
import megameklab.ui.MegaMekLabMainUI;
import megameklab.ui.generalUnit.StatusBar;
import megameklab.ui.util.IntRangeTextField;
import megameklab.util.UnitUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

@ExtendWith(value = InitializeTypes.class)
class BFSStructureTabTest {

    @Test
    void statusBarValidateButtonUsesStandardWorkflow() throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        asset.addSpecial(BFSSpecial.of("Popup"));
        BFSMainUI editor = new BFSMainUI(asset, "asset.bfs");
        SwingUtilities.invokeAndWait(editor::onActivated);
        BFSStatusBar statusBar = find(editor, BFSStatusBar.class);
        JButton validate = findAll(statusBar, JButton.class)
              .filter(button -> "Validate".equals(button.getText())).findFirst().orElseThrow();

        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<UnitUtil> validation = mockStatic(UnitUtil.class)) {
                validate.doClick();
                validation.verify(() -> UnitUtil.showValidation(same(asset), any()));
            }
        });
    }

    @Test
    void baseStatusBarValidatesOnlyTheEnabledLinkedAsset() throws Exception {
        BattlefieldSupportAsset base = new BattlefieldSupportAsset();
        BFSLinkedAssetSupport support = new BFSLinkedAssetSupport(() -> base);
        BattlefieldSupportAsset linkedAsset = support.getBattlefieldSupportAssetCarrier();
        linkedAsset.addSpecial(BFSSpecial.of("Popup"));
        support.setBattlefieldSupportAssetEnabled(true);
        MegaMekLabMainUI editor = mock(MegaMekLabMainUI.class);
        when(editor.getEntity()).thenReturn(base);
        when(editor.getBattlefieldSupportAsset()).thenAnswer(invocation -> support.getEnabledAsset());
        StatusBar statusBar = new StatusBar(editor);
        JButton validate = findAll(statusBar, JButton.class)
              .filter(button -> "Validate".equals(button.getText())).findFirst().orElseThrow();

        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<UnitUtil> validation = mockStatic(UnitUtil.class)) {
                validate.doClick();
                validation.verify(() -> UnitUtil.showValidation(same(base), same(linkedAsset), any()));
                support.setBattlefieldSupportAssetEnabled(false);
                validate.doClick();
                validation.verify(() -> UnitUtil.showValidation(same(base), isNull(), any()));
            }
        });
        assertTrue(linkedAsset.getSpecials().contains(BFSSpecial.of("Popup")));
    }

    @Test
    void pendingTextIsCommittedBeforeRefresh() throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        asset.setChassis("Original");
        BFSMainUI editor = new BFSMainUI(asset, "asset.bfs");
        SwingUtilities.invokeAndWait(editor::onActivated);
        BFSStructureTab tab = find(editor, BFSStructureTab.class);
        JTextField chassis = findAll(tab, JTextField.class)
              .filter(field -> "Original".equals(field.getText()))
              .findFirst().orElseThrow();

        SwingUtilities.invokeAndWait(() -> chassis.setText("Pending Name"));
        SwingUtilities.invokeAndWait(tab::commitChanges);

        assertEquals("Pending Name", asset.getChassis());
    }

    @Test
    void focusedSaveRetainsPriorYearForEmptyPendingInput() throws Exception {
        YearEditor fixture = createYearEditor();
        int priorYear = fixture.asset().getYear();

        SwingUtilities.invokeAndWait(() -> fixture.field().setText(""));
        assertEquals(priorYear, fixture.asset().getYear());
        SwingUtilities.invokeAndWait(fixture.editor()::commitForSave);

        assertEquals(priorYear, fixture.asset().getYear());
        assertEquals(String.valueOf(priorYear), fixture.field().getText());
    }

    @Test
    void focusedSaveClampsPendingYearBelowMinimum() throws Exception {
        YearEditor fixture = createYearEditor();
        int priorYear = fixture.asset().getYear();
        int minimum = fixture.field().getMinimum();

        SwingUtilities.invokeAndWait(() -> fixture.field().setText(String.valueOf(minimum - 1)));
        assertEquals(priorYear, fixture.asset().getYear());
        SwingUtilities.invokeAndWait(fixture.editor()::commitForSave);

        assertEquals(minimum, fixture.asset().getYear());
        assertEquals(String.valueOf(minimum), fixture.field().getText());
    }

    @Test
    void focusedSaveClampsPendingYearAboveMaximum() throws Exception {
        YearEditor fixture = createYearEditor();
        int priorYear = fixture.asset().getYear();
        int maximum = fixture.field().getMaximum();

        SwingUtilities.invokeAndWait(() -> fixture.field().setText(String.valueOf(maximum + 1)));
        assertEquals(priorYear, fixture.asset().getYear());
        SwingUtilities.invokeAndWait(fixture.editor()::commitForSave);

        assertEquals(maximum, fixture.asset().getYear());
        assertEquals(String.valueOf(maximum), fixture.field().getText());
    }

    @Test
    void standaloneEmbeddedArtChangesNotifyDirtyTrackingAndCanBeReverted() throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        BFSMainUI editor = new BFSMainUI(asset, "asset.bfs");
        SwingUtilities.invokeAndWait(editor::onActivated);
        BFSStructureTab tab = find(editor, BFSStructureTab.class);
        flushEdt();

        String encodedIcon = ImageUtil.base64TextEncodeImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
        SwingUtilities.invokeAndWait(() -> tab.setEmbeddedIcon(encodedIcon));
        flushEdt();
        assertTrue(((BattlefieldSupportAsset) editor.getEntity()).hasEmbeddedIcon());
        assertTrue(editor.isDirty());
        assertTrue(editor.hasUndo());

        SwingUtilities.invokeAndWait(editor::undo);
        flushEdt();
        assertFalse(((BattlefieldSupportAsset) editor.getEntity()).hasEmbeddedIcon());
    }

    @Test
    void regularSkillZeroCannotHaveVeteranProfile() {
        assertFalse(BFSStructureTab.canHaveVeteranProfile(0));
        assertTrue(BFSStructureTab.canHaveVeteranProfile(1));
        assertTrue(BFSStructureTab.canHaveVeteranProfile(12));
    }

    @Test
    void ecmDefaultsToSixWithoutRestrictingItsAuthoredValue() throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        BFSStructureTab tab = createAssetTab(asset);
        JComboBox<?> picker = specialPicker(tab);
        JSpinner value = findAll(tab, JSpinner.class)
              .filter(spinner -> ((SpinnerNumberModel) spinner.getModel()).getMaximum().equals(999))
              .findFirst().orElseThrow();

        SwingUtilities.invokeAndWait(() -> picker.setSelectedItem(BFSSpecialType.ECM));
        assertEquals(6, value.getValue());
        SwingUtilities.invokeAndWait(() -> {
            value.setValue(4);
            button(tab, "Add").doClick();
            tab.refresh();
        });
        assertTrue(asset.getSpecials().contains(BFSSpecial.of("ECM", 4)));
        assertEquals(4, value.getValue());
        SwingUtilities.invokeAndWait(() -> picker.setSelectedItem(BFSSpecialType.MASH));
        assertEquals(1, value.getValue());
        SwingUtilities.invokeAndWait(() -> button(tab, "Add").doClick());
        assertTrue(asset.getSpecials().contains(BFSSpecial.of("MASH", 1)));
    }

    @ParameterizedTest
    @CsvSource({
          "VEHICLE, false, false, false, false",
          "CONV_INFANTRY, false, true, true, false",
          "BATTLE_ARMOR, true, true, true, false",
          "EMPLACEMENT, false, false, false, true"
    })
    void offersOnlySpecialsForCurrentAssetType(BFSAssetType assetType, boolean mechanized, boolean swarm,
          boolean zipline, boolean popup) throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        asset.setAssetType(assetType);
        BFSStructureTab tab = createAssetTab(asset);

        assertEquals(mechanized, offersSpecial(tab, BFSSpecialType.MECHANIZED));
        assertEquals(swarm, offersSpecial(tab, BFSSpecialType.SWARM));
        assertEquals(zipline, offersSpecial(tab, BFSSpecialType.ZIPLINE));
        assertEquals(popup, offersSpecial(tab, BFSSpecialType.POPUP));
    }

    @Test
    void changingAssetTypeFiltersChoicesWithoutRemovingExistingSpecials() throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        BFSStructureTab tab = createAssetTab(asset);
        JComboBox<?> typePicker = findAll(tab, JComboBox.class)
              .filter(combo -> combo.getItemCount() > 0 && combo.getItemAt(0) instanceof BFSAssetType)
              .findFirst().orElseThrow();
        assertFalse(offersSpecial(tab, BFSSpecialType.POPUP));
        SwingUtilities.invokeAndWait(() -> {
            typePicker.setSelectedItem(BFSAssetType.EMPLACEMENT);
            specialPicker(tab).setSelectedItem(BFSSpecialType.POPUP);
            button(tab, "Add").doClick();
        });
        assertTrue(offersSpecial(tab, BFSSpecialType.POPUP));
        assertTrue(asset.getSpecials().contains(BFSSpecial.of("Popup")));
        assertTrue(UnitUtil.validateUnit(asset).isBlank());
        SwingUtilities.invokeAndWait(() -> typePicker.setSelectedItem(BFSAssetType.VEHICLE));

        assertFalse(offersSpecial(tab, BFSSpecialType.POPUP));
        assertTrue(asset.getSpecials().contains(BFSSpecial.of("Popup")));
        assertTrue(UnitUtil.validateUnit(asset).contains("Popup is not allowed"));
        SwingUtilities.invokeAndWait(() -> {
            find(tab, JList.class).setSelectedIndex(0);
            button(tab, "Remove Selected").doClick();
        });
        assertTrue(UnitUtil.validateUnit(asset).isBlank());
    }

    @Test
    void customSpecialsAreRetainedForValidationWithoutTypeWarnings() throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        BFSStructureTab tab = createAssetTab(asset);
        JTextField entry = findAll(tab, JTextField.class)
              .filter(field -> field.getColumns() == 10).findFirst().orElseThrow();

        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
                entry.setText("Popup");
                button(tab, "Add Custom").doClick();
                dialogs.verifyNoInteractions();
            }
        });
        assertTrue(asset.getSpecials().contains(BFSSpecial.of("Popup")));
        assertEquals("", entry.getText());
        assertTrue(UnitUtil.validateUnit(asset).contains("Popup is not allowed"));
        SwingUtilities.invokeAndWait(() -> {
            entry.setText("Future Special");
            button(tab, "Add Custom").doClick();
        });
        assertTrue(asset.getSpecials().contains(BFSSpecial.of("Future Special")));
    }

    @Test
    void invalidExistingSpecialsAreRetainedAndCanBeExplicitlyVerified() throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        asset.addSpecial(BFSSpecial.of("Mechanized"));
        BFSStructureTab tab = createAssetTab(asset);

        assertTrue(asset.getSpecials().contains(BFSSpecial.of("Mechanized")));
        assertEquals(BFSSpecial.of("Mechanized"), find(tab, JList.class).getModel().getElementAt(0));
        assertFalse(offersSpecial(tab, BFSSpecialType.MECHANIZED));
        assertInstanceOf(TestAsset.class, UnitUtil.getEntityVerifier(asset));
        assertTrue(UnitUtil.validateUnit(asset).contains("Mechanized is not allowed"));
    }

    private static BFSStructureTab createAssetTab(BattlefieldSupportAsset asset) throws Exception {
        BFSMainUI editor = new BFSMainUI(asset, "asset.bfs");
        SwingUtilities.invokeAndWait(editor::onActivated);
        return find(editor, BFSStructureTab.class);
    }

    private static JComboBox<?> specialPicker(BFSStructureTab tab) {
        return findAll(tab, JComboBox.class)
              .filter(combo -> combo.getItemCount() > 0 && combo.getItemAt(0) instanceof BFSSpecialType)
              .findFirst().orElseThrow();
    }

    private static boolean offersSpecial(BFSStructureTab tab, BFSSpecialType type) {
        JComboBox<?> picker = specialPicker(tab);
        for (int index = 0; index < picker.getItemCount(); index++) {
            if (picker.getItemAt(index) == type) {
                return true;
            }
        }
        return false;
    }

    private static JButton button(BFSStructureTab tab, String text) {
        return findAll(tab, JButton.class).filter(button -> text.equals(button.getText())).findFirst().orElseThrow();
    }

    private static YearEditor createYearEditor() throws Exception {
        BattlefieldSupportAsset asset = new BattlefieldSupportAsset();
        asset.setYear(3075);
        TestBFSMainUI editor = new TestBFSMainUI(asset);
        SwingUtilities.invokeAndWait(editor::onActivated);
        BFSStructureTab tab = find(editor, BFSStructureTab.class);
        IntRangeTextField field = find(tab, IntRangeTextField.class);
        return new YearEditor(asset, editor, field);
    }

    private record YearEditor(BattlefieldSupportAsset asset, TestBFSMainUI editor, IntRangeTextField field) { }

    private static final class TestBFSMainUI extends BFSMainUI {
        private TestBFSMainUI(BattlefieldSupportAsset asset) {
            super(asset, "asset.bfs");
        }

        private void commitForSave() {
            commitPendingEditorChanges();
        }
    }

    private static <T extends Component> T find(Container root, Class<T> type) {
        return findAll(root, type).findFirst().orElseThrow();
    }

    private static <T extends Component> java.util.stream.Stream<T> findAll(Container root, Class<T> type) {
        return Arrays.stream(root.getComponents()).flatMap(component -> {
            java.util.stream.Stream<T> own = type.isInstance(component)
                  ? java.util.stream.Stream.of(type.cast(component)) : java.util.stream.Stream.empty();
            return (component instanceof Container child)
                  ? java.util.stream.Stream.concat(own, findAll(child, type)) : own;
        });
    }

    private static void flushEdt() throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
        SwingUtilities.invokeAndWait(() -> { });
    }
}
