/*
 * Copyright (C) 2025-2026 The MegaMek Team. All Rights Reserved.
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
package megameklab.ui.infantry;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Objects;
import java.util.ResourceBundle;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.UIManager;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import megamek.common.units.ConvInfantry;
import megamek.common.units.EntityMovementMode;
import megamek.common.units.InfantryMount;
import megameklab.ui.EntitySource;
import megameklab.ui.generalUnit.BuildView;
import megameklab.ui.util.CustomComboBox;
import megameklab.ui.util.RefreshListener;

public class CICustomMountView extends BuildView implements ChangeListener {
    final static int MAX_MOUNT_VALUES = 10000;

    private RefreshListener refresh = null;
    private final EntitySource entitySource;

    private final ResourceBundle I18N = ResourceBundle.getBundle("megameklab.resources.Views");

    final JTextField txtMountName = new JTextField();
    private final JComboBox<InfantryMount.BeastSize> cbSize = new CustomComboBox<>(InfantryMount.BeastSize::displayName);
    final JTextField txtWeight = new JTextField();
    private final JSpinner spnMovementPoints = new JSpinner();
    private final JComboBox<EntityMovementMode> cbMovementMode = new JComboBox<>();
    private final JSpinner spnInfantryBonus = new JSpinner();
    private final JSpinner spnVehicleBonus = new JSpinner();
    private final JSpinner spnDamageDivisor = new JSpinner();
    private final JLabel lblMaxWaterDepth = createLabel(
          I18N,
          "lblMaxWaterDepth",
          "CIMountView.lblMaxWaterDepth.text",
          "CIMountView.lblMaxWaterDepth.tooltip"
    );
    private final JSpinner spnMaxWaterDepth = new JSpinner();
    private final JLabel lblSecondaryGround = createLabel(
          I18N,
          "lblSecondaryGround",
          "CIMountView.lblSecondaryGround.text",
          "CIMountView.lblSecondaryGround.tooltip"
    );
    private final JSpinner spnSecondaryGround = new JSpinner();
    private final JLabel lblUnderwaterEndurance = createLabel(
          I18N,
          "lblUnderwaterEndurance",
          "CIMountView.lblUnderwaterEndurance.text",
          "CIMountView.lblUnderwaterEndurance.tooltip"
    );
    private final JSpinner spnUWEndurance = new JSpinner();

    private final CIMountView mountView;

    public CICustomMountView(EntitySource eSource, CIMountView mountView) {
        entitySource = eSource;
        this.mountView = mountView;
        setUpPanels();
    }

    private void setUpPanels() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = STANDARD_INSETS;

        gbc.gridx = 0;
        add(createLabel(
              I18N,
              "lblMountName",
              "CIMountView.lblMountName.text",
              "CIMountView.lblMountName.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblSize",
              "CIMountView.lblSize.text",
              "CIMountView.lblSize.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblWeight",
              "CIMountView.lblWeight.text",
              "CIMountView.lblWeight.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblMovementPoints",
              "CIMountView.lblMovementPoints.text",
              "CIMountView.lblMovementPoints.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblMovementMode",
              "CIMountView.lblMovementMode.text",
              "CIMountView.lblMovementMode.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblInfantryBonus",
              "CIMountView.lblInfantryBonus.text",
              "CIMountView.lblInfantryBonus.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblVehicleBonus",
              "CIMountView.lblVehicleBonus.text",
              "CIMountView.lblVehicleBonus.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblDamageDivisor",
              "CIMountView.lblDamageDivisor.text",
              "CIMountView.lblDamageDivisor.tooltip"
        ), gbc);
        add(lblMaxWaterDepth, gbc);
        add(lblSecondaryGround, gbc);
        add(lblUnderwaterEndurance, gbc);

        gbc.gridx++;
        gbc.weightx = 1;
        txtMountName.setToolTipText(I18N.getString("CIMountView.lblMountName.tooltip"));
        txtMountName.addCaretListener(ev -> mountView.checkValid());
        add(txtMountName, gbc);
        cbSize.setToolTipText(I18N.getString("CIMountView.lblSize.tooltip"));
        for (var size : InfantryMount.BeastSize.values()) {
            cbSize.addItem(size);
        }
        add(cbSize, gbc);
        txtWeight.setToolTipText(I18N.getString("CIMountView.lblWeight.tooltip"));
        txtWeight.setHorizontalAlignment(JTextField.RIGHT);
        txtWeight.addCaretListener(ev -> mountView.checkValid());
        add(txtWeight, gbc);
        spnMovementPoints.setToolTipText(I18N.getString("CIMountView.lblMovementPoints.tooltip"));
        initializeSpinner(spnMovementPoints);
        spnMovementPoints.setModel(new SpinnerNumberModel(1, 1, MAX_MOUNT_VALUES, 1));
        add(spnMovementPoints, gbc);
        cbMovementMode.setToolTipText(I18N.getString("CIMountView.lblMovementMode.tooltip"));
        cbMovementMode.addItem(EntityMovementMode.INF_LEG);
        cbMovementMode.addItem(EntityMovementMode.INF_JUMP);
        cbMovementMode.addItem(EntityMovementMode.VTOL);
        cbMovementMode.addItem(EntityMovementMode.NAVAL);
        cbMovementMode.addItem(EntityMovementMode.SUBMARINE);
        cbMovementMode.addItemListener(ev -> movementModeChanged());
        add(cbMovementMode, gbc);
        spnInfantryBonus.setToolTipText(I18N.getString("CIMountView.lblInfantryBonus.tooltip"));
        initializeSpinner(spnInfantryBonus);
        spnInfantryBonus.setModel(new SpinnerNumberModel(0, 0, MAX_MOUNT_VALUES, 1));
        add(spnInfantryBonus, gbc);
        spnVehicleBonus.setToolTipText(I18N.getString("CIMountView.lblVehicleBonus.tooltip"));
        initializeSpinner(spnVehicleBonus);
        spnVehicleBonus.setModel(new SpinnerNumberModel(0, 0, MAX_MOUNT_VALUES, 1));
        add(spnVehicleBonus, gbc);
        spnDamageDivisor.setToolTipText(I18N.getString("CIMountView.lblDamageDivisor.tooltip"));
        initializeSpinner(spnDamageDivisor);
        spnDamageDivisor.setModel(new SpinnerNumberModel(1.0, 1.0, MAX_MOUNT_VALUES, 0.5));
        add(spnDamageDivisor, gbc);
        spnMaxWaterDepth.setToolTipText(I18N.getString("CIMountView.lblMaxWaterDepth.tooltip"));
        spnMaxWaterDepth.setModel(new SpinnerNumberModel(0, 0, MAX_MOUNT_VALUES, 1));
        initializeSpinner(spnMaxWaterDepth);
        add(spnMaxWaterDepth, gbc);
        spnSecondaryGround.setToolTipText(I18N.getString("CIMountView.lblSecondaryGround.tooltip"));
        initializeSpinner(spnSecondaryGround);
        spnSecondaryGround.setModel(new SpinnerNumberModel(0, 0, MAX_MOUNT_VALUES, 1));
        add(spnSecondaryGround, gbc);
        spnUWEndurance.setToolTipText(I18N.getString("CIMountView.lblUnderwaterEndurance.tooltip"));
        initializeSpinner(spnUWEndurance);
        spnUWEndurance.setModel(new SpinnerNumberModel(0, 0, MAX_MOUNT_VALUES, 1));
        add(spnUWEndurance, gbc);

        movementModeChanged();
    }

    private void initializeSpinner(JSpinner spinner) {
        JFormattedTextField tf = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        tf.setEditable(false);
        tf.setBackground(UIManager.getColor("TextField.background"));
    }

    public void refresh() {
        InfantryMount mount = getInfantry().getMount();
        if (mount != null) {
            txtMountName.setText(mount.name());
            cbSize.setSelectedItem(mount.size());
            txtWeight.setText(String.valueOf(mount.weight()));
            spnMovementPoints.setValue(mount.getMP());
            cbMovementMode.setSelectedItem(mount.movementMode());
            spnInfantryBonus.setValue(mount.getBurstDamageDice());
            spnVehicleBonus.setValue(mount.vehicleDamage());
            spnDamageDivisor.setValue(mount.damageDivisor());
            spnMaxWaterDepth.setValue(mount.maxWaterDepth());
            spnSecondaryGround.setValue(mount.secondaryGroundMP());
            spnUWEndurance.setValue(mount.getUWEndurance());
        }
    }

    void movementModeChanged() {
        EntityMovementMode mode = Objects.requireNonNull((EntityMovementMode) cbMovementMode.getSelectedItem());
        lblMaxWaterDepth.setEnabled(!mode.isSubmarine());
        spnMaxWaterDepth.setEnabled(!mode.isSubmarine());
        lblSecondaryGround.setEnabled(!mode.isLegInfantry());
        spnSecondaryGround.setEnabled(!mode.isLegInfantry());
        lblUnderwaterEndurance.setEnabled(mode.isSubmarine());
        spnUWEndurance.setEnabled(mode.isSubmarine());
    }

    public void addRefreshedListener(RefreshListener l) {
        refresh = l;
    }

    private double getCustomWeight() {
        double weight = 0.5;
        try {
            weight = Double.parseDouble(txtWeight.getText());
        } catch (NumberFormatException ex) {
            txtWeight.setText(String.valueOf(weight));
        }
        return weight;
    }

    InfantryMount customMount() {
        EntityMovementMode mode = (EntityMovementMode) Objects.requireNonNull(cbMovementMode.getSelectedItem());
        return new InfantryMount(
              txtMountName.getText(),
              (InfantryMount.BeastSize) cbSize.getSelectedItem(),
              getCustomWeight(),
              (Integer) spnMovementPoints.getValue(),
              (EntityMovementMode) cbMovementMode.getSelectedItem(),
              (Integer) spnInfantryBonus.getValue(),
              (Integer) spnVehicleBonus.getValue(),
              (Double) spnDamageDivisor.getValue(),
              mode.isSubmarine() ? Integer.MAX_VALUE : (Integer) spnMaxWaterDepth.getValue(),
              mode.isLegInfantry() ? 0 : (Integer) spnSecondaryGround.getValue(),
              mode.isSubmarine() ? (Integer) spnUWEndurance.getValue() : 0
        );
    }

    private ConvInfantry getInfantry() {
        return (ConvInfantry) entitySource.getEntity();
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        JSpinner field = (JSpinner) e.getSource();
        double value = (Double) field.getModel().getValue();

        getInfantry().setCustomArmorDamageDivisor(value);
        if (refresh != null) {
            refresh.refreshStructure();
            refresh.refreshStatus();
            refresh.refreshPreview();
        }
        refresh();
    }
}
