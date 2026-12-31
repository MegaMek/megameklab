/*
 * Copyright (C) 2017-2026 The MegaMek Team. All Rights Reserved.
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
 * MechWarrior Copyright Microsoft Corporation. MegaMekLab was created under
 * Microsoft's "Game Content Usage Rules"
 * <https://www.xbox.com/en-US/developers/rules> and it is not endorsed by or
 * affiliated with Microsoft.
 */
package megameklab.ui.generalUnit;

import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.*;

import megamek.client.ui.baseComponents.BooksIcon;
import megamek.client.ui.baseComponents.DeleteIcon;
import megamek.client.ui.baseComponents.MulLinkIcon;
import megamek.client.ui.comboBoxes.MMComboBox;
import megamek.client.ui.dialogs.SourceChooserDialog;
import megamek.client.ui.util.DisplayTextField;
import megamek.client.ui.util.UIUtil;
import megamek.common.SimpleTechLevel;
import megamek.common.SourceBook;
import megamek.common.SourceBooks;
import megamek.common.TechAdvancement;
import megamek.common.enums.Faction;
import megamek.common.enums.FactionAffiliation;
import megamek.common.enums.TechBase;
import megamek.common.interfaces.ITechManager;
import megamek.common.interfaces.ITechnology;
import megamek.common.units.Entity;
import megamek.common.units.Mek;
import megamek.common.units.UnitRole;
import megamek.logging.MMLogger;
import megameklab.ui.listeners.BuildListener;
import megameklab.ui.util.CustomComboBox;
import megameklab.ui.util.FactionComboBox;
import megameklab.ui.util.IntRangeTextField;
import megameklab.util.CConfig;

/**
 * A panel for basic information common to all unit types: name, year, tech level and others.
 *
 * @author Neoancient
 */
public class BasicInfoView extends BuildView implements ITechManager, ActionListener, FocusListener {
    private static final MMLogger LOGGER = MMLogger.create(BasicInfoView.class);

    // region Variable Declarations
    private static final TechAdvancement TA_MIXED_TECH = Entity.getMixedTechAdvancement();
    private static final int CLAN_START = 2807;
    private static final int IS_MIXED_START = TA_MIXED_TECH.getIntroductionDate(false);
    private static final int CLAN_MIXED_START = TA_MIXED_TECH.getIntroductionDate(true);

    private static final int BASE_IS = 0;
    private static final int BASE_CLAN = 1;
    private static final int BASE_IS_MIXED = 2;
    private static final int BASE_CLAN_MIXED = 3;

    private static final String SOURCE_TOOLTIP_TEMPLATE =
            "%s<br>Product Code: %s<br>Saved to file as: %s";

    private String[] techBaseNames;
    private TechAdvancement baseTA;

    private final ResourceBundle I18N = ResourceBundle.getBundle("megameklab.resources.Views");
    private final JTextField txtChassis = new JTextField();
    private final JTextField txtClanName = new JTextField();
    private final JLabel lblClanName = createLabel(
          I18N, "lblClanName",
          "BasicInfoView.txtClanName.text",
          "BasicInfoView.txtClanName.tooltip"
    );
    private final JTextField txtModel = new JTextField();
    private final IntRangeTextField txtYear = new IntRangeTextField();
    private final IntRangeTextField txtBuildYear = new IntRangeTextField();
    private final JLabel lblBuildYear = createLabel(
          I18N,
          "lblBuildYear",
          "BasicInfoView.txtBuildYear.text",
          "BasicInfoView.txtBuildYear.tooltip"
    );
    private final FactionComboBox cbFaction = new FactionComboBox();
    private final JLabel lblFaction = createLabel(
          I18N,
          "lblFaction",
          "BasicInfoView.cbFaction.text",
          "BasicInfoView.cbFaction.tooltip"
    );
    private final DisplayTextField txtSource = new DisplayTextField(15);
    private final JButton sourceMulLinkButton = new JButton(new MulLinkIcon());
    private final DisplayTextField txtPublished = new DisplayTextField(15);
    private final JButton publishedMulLinkButton = new JButton(new MulLinkIcon());
    private final JLabel lblNonCanonSource = createLabel(
          I18N,
          "lblNonCanonSource",
          "BasicInfoView.lblNonCanonSource.text"
    );
    private final CustomComboBox<Integer> cbTechBase = new CustomComboBox<>(i -> String.valueOf(techBaseNames[i]));
    private final JComboBox<String> cbTechLevel = new JComboBox<>();
    private final IntRangeTextField txtManualBV = new IntRangeTextField(3);
    private final MMComboBox<UnitRole> cbRole = new MMComboBox<>("Role Combo");
    private final JLabel lblMul2Id = createLabel(
          I18N,
          "lblMul2Id",
          "BasicInfoView.lblMul2Id.text",
          "BasicInfoView.lblMul2Id.tooltip"
    );
    private final JTextField txtMul2Id = new JTextField(10);
    private final JButton browseMul = new JButton(new MulLinkIcon());

    // Optional Battlefield Support Asset toggle, hidden unless enabled for an eligible unit editor. Governs whether the
    // editor's Asset tab is shown; not an entity property, so it is set by the owning structure tab, not setFromEntity.
    private final JCheckBox chkBattlefieldSupportAsset = new JCheckBox(
          I18N.getString("BasicInfoView.battlefieldSupportAsset.text"));

    private final List<BuildListener> listeners = new CopyOnWriteArrayList<>();
    private final SourceBooks sourceBooks = new SourceBooks();

    private int prevYear = 3145;
    private int prevBuildYear = -1;
    private int gameYearOverride = -1;
    private String sourceAbbreviation = "";
    private String publishedAbbreviation = "";
    private Entity currentEntity;
    // endregion Variable Declarations

    // region Constructors
    public BasicInfoView(TechAdvancement baseTA) {
        this.baseTA = baseTA;
        initUI();
    }
    // endregion Constructors

    private void initUI() {
        techBaseNames = I18N.getString("BasicInfoView.cbTechBase.values").split(",");

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = STANDARD_INSETS;

        gbc.gridy = 0;
        add(createLabel(
              I18N,
              "lblChassis",
              "BasicInfoView.txtChassis.text",
              "BasicInfoView.txtChassis.tooltip"
        ), gbc);
        gbc.weightx = 1;
        txtChassis.setToolTipText(I18N.getString("BasicInfoView.txtChassis.tooltip"));
        add(txtChassis, gbc);
        txtChassis.addFocusListener(this);

        gbc.gridy++;
        gbc.weightx = 0;
        add(lblClanName, gbc);
        gbc.weightx = 1;
        txtClanName.setToolTipText(I18N.getString("BasicInfoView.txtModel.tooltip"));
        add(txtClanName, gbc);
        txtClanName.addFocusListener(this);

        gbc.gridy++;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblModel",
              "BasicInfoView.txtModel.text",
              "BasicInfoView.txtModel.tooltip"
        ), gbc);
        gbc.weightx = 1;

        JPanel modelPanel = new JPanel(new GridBagLayout());
        GridBagConstraints modelGbc = new GridBagConstraints();
        modelGbc.fill = GridBagConstraints.HORIZONTAL;
        modelGbc.anchor = GridBagConstraints.EAST;
        modelGbc.insets = STANDARD_INSETS;

        modelGbc.gridy = 0;
        modelGbc.weightx = 1;
        txtModel.setToolTipText(I18N.getString("BasicInfoView.txtModel.tooltip"));
        modelPanel.add(txtModel, modelGbc);
        txtModel.addFocusListener(this);
        modelGbc.weightx = 0;
        lblNonCanonSource.setForeground(Color.YELLOW);
        modelPanel.add(lblNonCanonSource, modelGbc);

        add(modelPanel, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
        add(lblMul2Id, gbc);
        lblMul2Id.addFocusListener(this);
        gbc.weightx = 1;

        JPanel mulPanel = new JPanel(new GridBagLayout());
        GridBagConstraints mulGbc = new GridBagConstraints();
        mulGbc.fill = GridBagConstraints.HORIZONTAL;
        mulGbc.anchor = GridBagConstraints.EAST;
        mulGbc.insets = STANDARD_INSETS;

        mulGbc.gridy = 0;
        mulGbc.weightx = 1;
        mulPanel.add(txtMul2Id, mulGbc);
        mulGbc.weightx = 0;
        browseMul.setToolTipText(I18N.getString("BasicInfoView.browseMul.tooltip"));
        mulPanel.add(browseMul, mulGbc);
        browseMul.addActionListener(e -> UIUtil.showMUL(txtMul2Id.getText().trim(), this));

        add(mulPanel, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblYear",
              "BasicInfoView.txtYear.text",
              "BasicInfoView.txtYear.tooltip"
        ), gbc);
        gbc.weightx = 1;

        JPanel yearPanel = new JPanel(new GridBagLayout());
        GridBagConstraints yearGbc = new GridBagConstraints();
        yearGbc.fill = GridBagConstraints.HORIZONTAL;
        yearGbc.anchor = GridBagConstraints.EAST;
        yearGbc.insets = STANDARD_INSETS;

        yearGbc.gridy = 0;
        yearGbc.weightx = 1;
        txtYear.setToolTipText(I18N.getString("BasicInfoView.txtYear.tooltip"));
        txtYear.setMaximum(9999);
        yearPanel.add(txtYear, yearGbc);
        txtYear.addFocusListener(this);
        yearGbc.weightx = 0;
        yearPanel.add(lblBuildYear, yearGbc);
        yearGbc.weightx = 1;
        txtBuildYear.setToolTipText(I18N.getString("BasicInfoView.txtBuildYear.tooltip"));
        txtBuildYear.setMaximum(9999);
        txtBuildYear.setMinimum(0);
        yearPanel.add(txtBuildYear, yearGbc);
        txtBuildYear.addFocusListener(this);

        add(yearPanel, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
        add(lblFaction, gbc);
        gbc.weightx = 1;
        cbFaction.setToolTipText(I18N.getString("BasicInfoView.cbFaction.tooltip"));
        add(cbFaction, gbc);
        cbFaction.addActionListener(this);
        cbFaction.setPrototypeDisplayValue(Faction.NONE);

        gbc.gridy++;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblSource",
              "BasicInfoView.txtSource.text",
              "BasicInfoView.txtSource.tooltip"
        ), gbc);
        gbc.weightx = 1;

        JPanel sourcePanel = new JPanel(new GridBagLayout());
        GridBagConstraints sourceGbc = new GridBagConstraints();
        sourceGbc.fill = GridBagConstraints.HORIZONTAL;
        sourceGbc.anchor = GridBagConstraints.EAST;
        sourceGbc.insets = STANDARD_INSETS;

        sourceGbc.gridy = 0;
        sourceGbc.weightx = 1;
        txtSource.setEditable(false);
        txtSource.setToolTipText(I18N.getString("BasicInfoView.txtSource.tooltip"));
        sourcePanel.add(txtSource, sourceGbc);
        sourceGbc.weightx = 0;
        var clearSourceButton = new JButton(new DeleteIcon());
        clearSourceButton.setToolTipText(I18N.getString("BasicInfoView.deleteSource.tooltip"));
        clearSourceButton.addActionListener(e -> setSource(""));
        sourcePanel.add(clearSourceButton, sourceGbc);
        var editSourceButton = new JButton(new BooksIcon());
        sourcePanel.add(editSourceButton, sourceGbc);
        editSourceButton.setToolTipText(I18N.getString("BasicInfoView.configSource.tooltip"));
        sourceMulLinkButton.setToolTipText(I18N.getString("BasicInfoView.browseSourcebook.tooltip"));
        sourceMulLinkButton.addActionListener(event -> openSourcebookPage(sourceAbbreviation));
        sourcePanel.add(sourceMulLinkButton, sourceGbc);
        editSourceButton.addActionListener(e -> {
            String result = SourceChooserDialog.showMultiChoiceDialog(getRootPane(), true, sourceAbbreviation);
            if (result != null) {
                setSource(result);
            }
        });

        add(sourcePanel, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblPublished",
              "BasicInfoView.txtPublished.text",
              "BasicInfoView.txtPublished.tooltip"
        ), gbc);
        gbc.weightx = 1;

        JPanel publishedPanel = new JPanel(new GridBagLayout());
        GridBagConstraints publishedGbc = new GridBagConstraints();
        publishedGbc.fill = GridBagConstraints.HORIZONTAL;
        publishedGbc.anchor = GridBagConstraints.EAST;
        publishedGbc.insets = STANDARD_INSETS;

        publishedGbc.gridy = 0;
        publishedGbc.weightx = 1;
        txtPublished.setEditable(false);
        txtPublished.setToolTipText(I18N.getString("BasicInfoView.txtPublished.tooltip"));
        publishedPanel.add(txtPublished, publishedGbc);
        publishedGbc.weightx = 0;
        var clearPublishedButton = new JButton(new DeleteIcon());
        clearPublishedButton.setToolTipText(I18N.getString("BasicInfoView.deletePublished.tooltip"));
        clearPublishedButton.addActionListener(e -> setPublished(""));
        publishedPanel.add(clearPublishedButton, publishedGbc);
        var editPublishedButton = new JButton(new BooksIcon());
        publishedPanel.add(editPublishedButton, publishedGbc);
        editPublishedButton.setToolTipText(I18N.getString("BasicInfoView.configPublished.tooltip"));
        publishedMulLinkButton.setToolTipText(I18N.getString("BasicInfoView.browseSourcebook.tooltip"));
        publishedMulLinkButton.addActionListener(event -> openSourcebookPage(publishedAbbreviation));
        publishedPanel.add(publishedMulLinkButton, publishedGbc);
        editPublishedButton.addActionListener(e -> {
            String result = SourceChooserDialog.showMultiChoiceDialog(getRootPane(), true, publishedAbbreviation);
            if (result != null) {
                setPublished(result);
            }
        });

        add(publishedPanel, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblTechBase",
              "BasicInfoView.cbTechBase.text",
              "BasicInfoView.cbTechBase.tooltip"
        ), gbc);
        gbc.weightx = 1;
        cbTechBase.setToolTipText(I18N.getString("BasicInfoView.cbTechBase.tooltip"));
        add(cbTechBase, gbc);
        cbTechBase.addActionListener(this);
        cbTechBase.setPrototypeDisplayValue(0);

        gbc.gridy++;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblTechLevel",
              "BasicInfoView.cbTechLevel.text",
              "BasicInfoView.cbTechLevel.tooltip"
        ), gbc);
        gbc.weightx = 1;
        cbTechLevel.setToolTipText(I18N.getString("BasicInfoView.cbTechLevel.tooltip"));
        add(cbTechLevel, gbc);
        cbTechLevel.addActionListener(this);
        cbTechLevel.setPrototypeDisplayValue(CB_SIZE_VALUE);
        refreshTechBase();

        gbc.gridy++;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblManualBV",
              "BasicInfoView.txtManualBV.text",
              "BasicInfoView.txtManualBV.tooltip"
        ), gbc);
        gbc.weightx = 1;
        txtManualBV.setToolTipText(I18N.getString("BasicInfoView.txtManualBV.tooltip"));
        add(txtManualBV, gbc);
        txtManualBV.addFocusListener(this);

        gbc.gridy++;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblRole",
              "BasicInfoView.txtRole.text",
              "BasicInfoView.txtRole.tooltip"
        ), gbc);
        gbc.weightx = 1;
        cbRole.setToolTipText(I18N.getString("BasicInfoView.txtRole.tooltip"));
        add(cbRole, gbc);
        cbRole.addActionListener(this);
        cbRole.setPrototypeDisplayValue(UnitRole.ATTACK_FIGHTER);
        // Show the role UNDETERMINED as an empty selection to differentiate it from NONE
        // UNDETERMINED means that no role at all will be saved to the unit
        cbRole.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                  boolean cellHasFocus) {
                if (value == UnitRole.UNDETERMINED) {
                    value = " ";
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });

        lblFaction.setVisible(CConfig.getBooleanParam(CConfig.TECH_SHOW_FACTION));
        cbFaction.setVisible(CConfig.getBooleanParam(CConfig.TECH_SHOW_FACTION));

        gbc.gridx = 1;
        gbc.gridy++;
        chkBattlefieldSupportAsset.setToolTipText(I18N.getString("BasicInfoView.battlefieldSupportAsset.tooltip"));
        add(chkBattlefieldSupportAsset, gbc);
        chkBattlefieldSupportAsset.addActionListener(this);
        // Hidden by default; only eligible unit editors show it via showBattlefieldSupportAssetControl(true).
        chkBattlefieldSupportAsset.setVisible(false);
    }

    /** Shows or hides the Battlefield Support Asset toggle row (shown only for eligible unit editors). */
    public void showBattlefieldSupportAssetControl(boolean visible) {
        chkBattlefieldSupportAsset.setVisible(visible);
    }

    /** Sets the checked state of the Battlefield Support Asset toggle without firing its listener. */
    public void setBattlefieldSupportAssetSelected(boolean selected) {
        chkBattlefieldSupportAsset.setSelected(selected);
    }

    public boolean isBattlefieldSupportAssetSelected() {
        return chkBattlefieldSupportAsset.isSelected();
    }

    /** Enables/disables the Battlefield Support Asset toggle (disabled when the unit's motive is an illegal asset). */
    public void setBattlefieldSupportAssetControlEnabled(boolean enabled) {
        chkBattlefieldSupportAsset.setEnabled(enabled);
    }

    public void setFromEntity(Entity en) {
        boolean useTP = CConfig.getBooleanParam(CConfig.TECH_PROGRESSION);
        currentEntity = en;
        baseTA = en.getConstructionTechAdvancement();
        txtYear.setMinimum(Math.max(baseTA.getIntroductionDate(useClanTechBase()), ITechnology.DATE_PS));
        refreshTechBase();
        setChassis(en.getChassis());
        txtClanName.setText(en.getClanChassisName());
        txtClanName.setVisible(en instanceof Mek);
        lblClanName.setVisible(en instanceof Mek);
        setModel(en.getModel());
        txtMul2Id.setText(en.getMul2Id());
        browseMul.setEnabled(en.hasMul2Id() && canBrowseDesktop());
        setYear(Math.max(en.getYear(), txtYear.getMinimum()));
        setBuildYear(en.getOriginalBuildYear(), en.getYear());
        setSource(en.getSource());
        setPublished(en.getPublished());
        cbTechBase.removeActionListener(this);
        setTechBase(en.isClan(), en.isMixedTech());
        cbTechBase.addActionListener(this);
        cbTechLevel.removeActionListener(this);
        SimpleTechLevel lvl = useTP ? en.getSimpleLevel(getGameYear()) : en.getStaticTechLevel();
        setTechLevel(SimpleTechLevel.max(lvl,
              SimpleTechLevel.convertCompoundToSimple(en.getTechLevel())));
        cbTechLevel.addActionListener(this);
        setManualBV(en.getManualBV());
        cbRole.removeActionListener(this);
        cbRole.removeAllItems();
        for (UnitRole role : UnitRole.values()) {
            if (role.isAvailableTo(en)) {
                cbRole.addItem(role);
            }
        }
        cbRole.setSelectedItem(en.getRole());
        cbRole.addActionListener(this);

        // Set faction from entity before refreshing visibility
        cbFaction.removeActionListener(this);
        cbFaction.setSelectedItem(en.getTechFaction());
        cbFaction.addActionListener(this);

        refreshFaction();
    }

    public void setAsCustomization() {
        txtChassis.setEnabled(false);
        txtClanName.setEnabled(false);
        txtYear.setEnabled(false);
    }

    public void addListener(BuildListener l) {
        if (null != l) {
            listeners.add(l);
        }
    }

    public void removeListener(BuildListener l) {
        listeners.remove(l);
    }

    public String getChassis() {
        return txtChassis.getText();
    }

    public void setChassis(String chassis) {
        txtChassis.setText(chassis);
    }

    public String getModel() {
        return txtModel.getText();
    }

    public void setModel(String model) {
        txtModel.setText(model);
    }

    @Override
    public int getTechIntroYear() {
        final int buildYear = getBuildYear();
        final int introYear = txtYear.getIntVal();
        return Math.max(buildYear, introYear);
    }

    public void setYear(int year) {
        txtYear.setIntVal(year);
        refreshTechBase();
        updateBuildYearPlaceholder();
    }

    /**
     * Returns the intro year value
     * @return The intro year
     */
    private int getIntroYear() {
        return txtYear.getIntVal();
    }

    /**
     * Returns the build year value, or -1 if the field is empty (meaning "use intro year").
     */
    private int getBuildYear() {
        if (txtBuildYear.getText().isBlank()) {
            return -1;
        }
        return txtBuildYear.getIntVal(-1);
    }

    /**
     * Sets the build year field. If the build year equals the intro year (not explicitly set),
     * the field is left empty and the intro year is shown as placeholder text.
     *
     * @param buildYear the original build year value
     * @param introYear the intro year for comparison
     */
    public void setBuildYear(int buildYear, int introYear) {
        if (buildYear < 0 || buildYear == introYear) {
            txtBuildYear.setText("");
            prevBuildYear = -1;
        } else {
            txtBuildYear.setIntVal(buildYear);
            prevBuildYear = buildYear;
        }
        updateBuildYearPlaceholder();
    }

    /**
     * Updates the placeholder text of the build year field to show the current intro year.
     */
    private void updateBuildYearPlaceholder() {
        txtBuildYear.putClientProperty("JTextField.placeholderText",
              String.valueOf(getIntroYear()));
    }

    @Override
    public Faction getTechFaction() {
        if (!cbFaction.isVisible()) {
            return Faction.NONE;
        }
        Faction selectedFaction = (Faction) cbFaction.getSelectedItem();
        return (selectedFaction == null) ? Faction.NONE : selectedFaction;
    }

    public void setTechFaction(Faction techFaction) {
        cbFaction.setSelectedItem(techFaction);
    }

    /**
     * Sets a game year that replaces the tech year from the MegaMekLab settings for this view. Hosts such as MekHQ use
     * this to apply their own tech availability rules without changing the user's MegaMekLab configuration.
     *
     * @param gameYear The year to use for tech availability checks, or a value of zero or less to use the MegaMekLab
     *                 settings again. {@link Integer#MAX_VALUE} makes all tech available regardless of year.
     */
    public void setGameYearOverride(int gameYear) {
        gameYearOverride = gameYear;
    }

    @Override
    public int getGameYear() {
        if (gameYearOverride > 0) {
            return Math.max(getTechIntroYear(), gameYearOverride);
        }
        if (CConfig.getBooleanParam(CConfig.TECH_USE_YEAR)) {
            return Math.max(getTechIntroYear(), CConfig.getIntParam(CConfig.TECH_YEAR));
        }
        return getTechIntroYear();
    }

    @Override
    public List<Integer> getTechAvailabilityYears() {
        int gameYear = getGameYear();
        int buildYear = getBuildYear();
        if ((buildYear > 0) && (buildYear != gameYear)) {
            return List.of(gameYear, buildYear);
        }
        return List.of(gameYear);
    }

    public String getSource() {
        return sourceAbbreviation;
    }

    public void setSource(String source) {
        sourceAbbreviation = SourceBooks.normalizeSourceList(source);
        updateSourcebookControls(txtSource, sourceMulLinkButton, sourceAbbreviation,
              "BasicInfoView.txtSource.tooltip");
        updateNonCanonSourceLabel();
        listeners.forEach(l -> l.sourceChanged(sourceAbbreviation));
    }

    public String getPublished() {
        return publishedAbbreviation;
    }

    public void setPublished(String published) {
        publishedAbbreviation = SourceBooks.normalizeSourceList(published);
        updateSourcebookControls(txtPublished, publishedMulLinkButton, publishedAbbreviation,
              "BasicInfoView.txtPublished.tooltip");
        updateNonCanonSourceLabel();
        listeners.forEach(l -> l.publishedChanged(publishedAbbreviation));
    }

    private void updateSourcebookControls(DisplayTextField textField, JButton mulLinkButton, String sourceList,
          String defaultTooltipKey) {
        List<String> sources = SourceBooks.splitSourceList(sourceList);
        if (sources.isEmpty()) {
            textField.setText("");
            textField.setToolTipText(I18N.getString(defaultTooltipKey));
            mulLinkButton.setEnabled(false);
            return;
        }

        List<String> displaySources = new ArrayList<>();
        List<String> sourceTooltips = new ArrayList<>();
        for (String sourceName : sources) {
            Optional<SourceBook> book = sourceBooks.loadSourceBook(sourceName);
            if (book.isPresent()) {
                SourceBook sourceBook = book.get();
                String title = (sourceBook.getTitle() == null) ? sourceName : sourceBook.getTitle();
                displaySources.add(title);
                String sku = (sourceBook.getSku() == null) ? "" : sourceBook.getSku();
                String abbrev = (sourceBook.getAbbrev() == null) ? sourceName : sourceBook.getAbbrev();
                sourceTooltips.add(SOURCE_TOOLTIP_TEMPLATE.formatted(title, sku, abbrev));
            } else {
                displaySources.add(sourceName);
            }
        }
        textField.setText(String.join(", ", displaySources));
        if (sourceTooltips.isEmpty()) {
            textField.setToolTipText(I18N.getString(defaultTooltipKey));
        } else {
            textField.setToolTipText("<html>%s</html>".formatted(String.join("<hr>", sourceTooltips)));
        }
        mulLinkButton.setEnabled(shouldShowSourcebookLinkButton(sourceList));
    }

    private void updateNonCanonSourceLabel() {
        boolean showNonCanonSource = Entity.isNonCanonBySource(sourceAbbreviation, publishedAbbreviation);
        lblNonCanonSource.setVisible(showNonCanonSource);
    }

    /**
     * @return the entered manual BV value or -1 if it can't be parsed.
     */
    public int getManualBV() {
        return txtManualBV.getIntVal(-1);
    }

    public void setManualBV(int bv) {
        if (bv >= 0) {
            txtManualBV.setIntVal(bv);
        } else {
            txtManualBV.setText("");
        }
    }

    @Override
    public boolean useClanTechBase() {
        if (getTechIntroYear() < CLAN_START) {
            return false;
        } else {
            Integer selected = (Integer) cbTechBase.getSelectedItem();
            return ((null != selected)
                  && ((selected == BASE_CLAN) || (selected == BASE_CLAN_MIXED)));
        }
    }

    @Override
    public boolean useMixedTech() {
        if (getTechIntroYear() < CLAN_START) {
            return false;
        }
        Integer selected = (Integer) cbTechBase.getSelectedItem();
        return ((null != selected)
              && ((selected == BASE_IS_MIXED) || (selected == BASE_CLAN_MIXED)));
    }

    public void setTechBase(boolean clan, boolean mixed) {
        int item = 0;
        if (clan && (getTechIntroYear() > CLAN_START)) {
            item++;
        }

        if (mixed) {
            item += 2;
        }
        cbTechBase.setSelectedItem(item);
        refreshFaction();
    }

    @Override
    public SimpleTechLevel getTechLevel() {
        try {
            return SimpleTechLevel.parse((String) cbTechLevel.getSelectedItem());
        } catch (Exception e) {
            return SimpleTechLevel.STANDARD;
        }
    }

    public void setTechLevel(SimpleTechLevel level) {
        cbTechLevel.setSelectedItem(level.toString());
    }

    private void refreshTechBase() {
        Integer prev = (Integer) cbTechBase.getSelectedItem();
        cbTechBase.removeActionListener(this);
        cbTechBase.removeAllItems();
        // IS is available to anything that doesn't require a Clan tech base (e.g.
        // QuadVee, ProtoMek).
        // Clan is available to anything that doesn't require an IS tech base, is built
        // after the Clans
        // are formed, and not built by an IS faction before the Clan invasion.
        final boolean clanFaction = getTechFaction().getAffiliation().equals(FactionAffiliation.CLAN)
              || (getTechFaction() == Faction.NONE);
        final boolean sphereAvailable = baseTA.getTechBase() != TechBase.CLAN;
        final boolean clanAvailable = (getTechIntroYear() >= CLAN_START)
              && (baseTA.getTechBase() != TechBase.IS)
              && (clanFaction || (getTechIntroYear() >= IS_MIXED_START));
        final boolean mixedTechAvailable = (getTechIntroYear() >= IS_MIXED_START)
              || ((getTechIntroYear() >= CLAN_MIXED_START) && clanFaction);
        if (sphereAvailable) {
            cbTechBase.addItem(BASE_IS);
        }

        if (clanAvailable) {
            cbTechBase.addItem(BASE_CLAN);
        }

        if (sphereAvailable && mixedTechAvailable) {
            cbTechBase.addItem(BASE_IS_MIXED);
        }

        if (clanAvailable && mixedTechAvailable) {
            cbTechBase.addItem(BASE_CLAN_MIXED);
        }

        if (prev != null) {
            cbTechBase.setSelectedItem(prev);
        }
        cbTechBase.addActionListener(this);
        if ((cbTechBase.getSelectedItem() == null) || !cbTechBase.getSelectedItem().equals(prev)) {
            cbTechBase.setSelectedItem(0);
        }
        refreshTechLevel();
        refreshFaction();
    }

    private void refreshTechLevel() {
        SimpleTechLevel prev = getTechLevel();
        cbTechLevel.removeActionListener(this);
        cbTechLevel.removeAllItems();
        SimpleTechLevel baseLevel;
        if (CConfig.getBooleanParam(CConfig.TECH_PROGRESSION)) {
            baseLevel = baseTA.getSimpleLevel(getGameYear());
            if (useMixedTech()
                  && (baseLevel.ordinal() < Entity.getMixedTechAdvancement().getSimpleLevel(getGameYear())
                  .ordinal())) {
                baseLevel = Entity.getMixedTechAdvancement().getSimpleLevel(getGameYear());
            }
        } else {
            baseLevel = baseTA.getStaticTechLevel();
            if (useMixedTech()
                  && (baseLevel.ordinal() < Entity.getMixedTechAdvancement().getStaticTechLevel().ordinal())) {
                baseLevel = Entity.getMixedTechAdvancement().getStaticTechLevel();
            }
        }

        if (!useClanTechBase() && (SimpleTechLevel.INTRO.ordinal() == baseLevel.ordinal())) {
            cbTechLevel.addItem(SimpleTechLevel.INTRO.toString());
        }

        if (SimpleTechLevel.STANDARD.ordinal() >= baseLevel.ordinal()) {
            cbTechLevel.addItem(SimpleTechLevel.STANDARD.toString());
        }

        if (SimpleTechLevel.ADVANCED.ordinal() >= baseLevel.ordinal()) {
            cbTechLevel.addItem(SimpleTechLevel.ADVANCED.toString());
        }
        cbTechLevel.addItem(SimpleTechLevel.EXPERIMENTAL.toString());
        cbTechLevel.addItem(SimpleTechLevel.UNOFFICIAL.toString());
        cbTechLevel.setSelectedItem(prev.toString());
        cbTechLevel.addActionListener(this);
        if ((cbTechLevel.getSelectedItem() == null) || (!cbTechLevel.getSelectedItem().equals(prev.toString()))) {
            cbTechLevel.setSelectedIndex(0);
        }
    }

    private void refreshFaction() {
        boolean showFaction = CConfig.getBooleanParam(CConfig.TECH_SHOW_FACTION);
        // Also force visibility if a non-NONE faction is currently selected (e.g. loaded from file)
        Faction currentFaction = (Faction) cbFaction.getSelectedItem();
        boolean hasFaction = (currentFaction != null) && (currentFaction != Faction.NONE);
        if (showFaction || hasFaction) {
            cbFaction.removeActionListener(this);
            cbFaction.refresh(getTechIntroYear());
            cbFaction.setSelectedItem(currentFaction);
            cbFaction.addActionListener(this);
            if (cbFaction.getSelectedIndex() < 0) {
                cbFaction.setSelectedIndex(0);
            }
            lblFaction.setVisible(true);
            cbFaction.setVisible(true);
        } else {
            lblFaction.setVisible(false);
            cbFaction.setVisible(false);
        }
    }

    @Override
    public void focusGained(FocusEvent e) {
        if (e.getSource().equals(txtYear)) {
            prevYear = getIntroYear();
        } else if (e.getSource().equals(txtBuildYear)) {
            prevBuildYear = getBuildYear();
        }
    }

    @Override
    public void focusLost(FocusEvent e) {
        if (e.getSource() == txtChassis) {
            listeners.forEach(l -> l.chassisChanged(getChassis()));
        } else if (e.getSource() == txtClanName) {
            listeners.forEach(l -> l.clanNameChanged(txtClanName.getText()));
        } else if (e.getSource() == txtModel) {
            listeners.forEach(l -> l.modelChanged(getModel()));
        } else if (e.getSource() == txtMul2Id) {
            String id = txtMul2Id.getText().trim();
            if (id.isEmpty() || Entity.isValidMul2Id(id)) {
                txtMul2Id.setText(id);
                browseMul.setEnabled(!id.isEmpty() && canBrowseDesktop());
                listeners.forEach(l -> l.mul2IdChanged(id));
            } else {
                txtMul2Id.setText(currentEntity.getMul2Id());
            }
        } else if (e.getSource() == txtYear) {
            try {
                int year = Math.max(getTechIntroYear(), baseTA.getIntroductionDate(useClanTechBase()));
                listeners.forEach(l -> l.yearChanged(year));
                prevYear = year;
            } catch (Exception ex) {
                // If text is not a legal integer value, reset to the previous value
                LOGGER.error("", ex);
            } finally {
                setYear(prevYear);
            }
        } else if (e.getSource() == txtBuildYear) {
            int buildYear = getBuildYear();
            prevBuildYear = buildYear;
            listeners.forEach(l -> l.buildYearChanged(buildYear));
        } else if (e.getSource() == txtManualBV) {
            int manualBv = getManualBV();
            txtManualBV.setText((manualBv > 0) ? String.valueOf(manualBv) : "");
            listeners.forEach(l -> l.manualBVChanged(manualBv));
        }
        listeners.forEach(BuildListener::refreshSummary);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cbFaction) {
            Faction selectedFaction = getTechFaction();
            listeners.forEach(l -> l.factionChanged(selectedFaction));
            listeners.forEach(BuildListener::updateTechLevel);
            refreshTechBase();
        } else if (e.getSource() == cbTechBase) {
            listeners.forEach(l -> l.techBaseChanged(useClanTechBase(), useMixedTech()));
            refreshTechLevel();
        } else if (e.getSource() == cbTechLevel) {
            listeners.forEach(l -> l.techLevelChanged(getTechLevel()));
        } else if (e.getSource() == cbRole) {
            UnitRole newRole = (cbRole.getSelectedItem() == null) ? UnitRole.UNDETERMINED : cbRole.getSelectedItem();
            listeners.forEach(l -> l.roleChanged(newRole));
        } else if (e.getSource() == chkBattlefieldSupportAsset) {
            listeners.forEach(l -> l.battlefieldSupportAssetToggled(chkBattlefieldSupportAsset.isSelected()));
        }
        listeners.forEach(BuildListener::refreshSummary);
    }

    @Override
    public boolean unofficialNoYear() {
        return CConfig.getBooleanParam(CConfig.TECH_UNOFFICIAL_NO_YEAR);
    }

    @Override
    public boolean useVariableTechLevel() {
        return CConfig.getBooleanParam(CConfig.TECH_PROGRESSION);
    }

    @Override
    public boolean showExtinct() {
        return CConfig.getBooleanParam(CConfig.TECH_EXTINCT)
              || ((currentEntity instanceof Mek mek) && mek.isFrankenMek());
    }

    /**
     * The sourcebook link button should be shown when any selected sourcebook has a link and the system seems to
     * support calling a standard browser.
     *
     * @return true when the "Open Sourcebook Page in Browser" Button can be used
     */
    private boolean shouldShowSourcebookLinkButton(String sourceList) {
        return canBrowseDesktop() && sourceBooks.loadSourceBooks(sourceList)
              .stream()
              .anyMatch(BasicInfoView::hasLinkUrl);
    }

    private boolean canBrowseDesktop() {
        try {
            return Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /**
     * Opens the sourcebook's shop page (or its Master Unit List page, if it has no shop page) in the System
     * Standard Explorer, if possible.
     */
    private void openSourcebookPage(String sourceList) {
        List<SourceBook> sourcebooksWithLink = sourceBooks.loadSourceBooks(sourceList)
              .stream()
              .filter(BasicInfoView::hasLinkUrl)
              .toList();
        if (sourcebooksWithLink.isEmpty()) {
            return;
        }

        SourceBook sourceBook = (sourcebooksWithLink.size() == 1)
              ? sourcebooksWithLink.getFirst()
              : chooseSourcebookPage(sourcebooksWithLink).orElse(null);
        if (sourceBook != null) {
            openSourcebookPage(sourceBook);
        }
    }

    private Optional<SourceBook> chooseSourcebookPage(List<SourceBook> sourcebooksWithLink) {
        JList<SourceBook> sourceBookList = new JList<>(sourcebooksWithLink.toArray(SourceBook[]::new));
        sourceBookList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sourceBookList.setSelectedIndex(0);
        sourceBookList.setVisibleRowCount(Math.min(sourcebooksWithLink.size(), 8));
        sourceBookList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                  boolean cellHasFocus) {
                if (value instanceof SourceBook sourceBook) {
                    value = sourcebookDisplayName(sourceBook);
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });

        JScrollPane scrollPane = new JScrollPane(sourceBookList);
        JOptionPane optionPane = new JOptionPane(scrollPane, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = optionPane.createDialog(this, "Open Sourcebook Page");
        sourceBookList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if ((event.getClickCount() == 2) && (sourceBookList.locationToIndex(event.getPoint()) >= 0)) {
                    optionPane.setValue(JOptionPane.OK_OPTION);
                    dialog.setVisible(false);
                }
            }
        });
        dialog.setVisible(true);

        Object value = optionPane.getValue();
        if (value instanceof Integer selectedValue && selectedValue == JOptionPane.OK_OPTION) {
            return Optional.ofNullable(sourceBookList.getSelectedValue());
        }
        return Optional.empty();
    }

    private void openSourcebookPage(SourceBook sourceBook) {
        try {
            Desktop.getDesktop().browse(URI.create(sourceBook.getLinkUrl()));
        } catch (Exception ex) {
            LOGGER.error("", ex);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static boolean hasLinkUrl(SourceBook sourceBook) {
        return sourceBook.getLinkUrl() != null;
    }

    private static String sourcebookDisplayName(SourceBook sourceBook) {
        String abbrev = (sourceBook.getAbbrev() == null || sourceBook.getAbbrev().isBlank())
              ? sourceBook.getLinkUrl()
              : sourceBook.getAbbrev();
        String title = (sourceBook.getTitle() == null || sourceBook.getTitle().isBlank())
              ? abbrev
              : sourceBook.getTitle();
        return title.equals(abbrev) ? title : "%s (%s)".formatted(title, abbrev);
    }
}
