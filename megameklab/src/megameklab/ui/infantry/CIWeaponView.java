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
package megameklab.ui.infantry;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import megamek.client.ui.util.DisplayTextField;
import megamek.common.SimpleTechLevel;
import megamek.common.equipment.Mounted;
import megamek.common.interfaces.ITechManager;
import megamek.common.units.ConvInfantry;
import megamek.common.units.EntityMovementMode;
import megamek.common.verifier.TestInfantry;
import megameklab.ui.generalUnit.BuildView;
import megameklab.ui.listeners.InfantryBuildListener;
import megameklab.util.InfantryUtil;

/**
 * Panel for conventional infantry weapons (primary, secondary, field gun). The only editable controls are for changing
 * the number of secondary weapons and field guns.
 *
 * @author Neoancient
 */
public class CIWeaponView extends BuildView implements ActionListener {
    private final List<InfantryBuildListener> listeners = new CopyOnWriteArrayList<>();

    public void addListener(InfantryBuildListener l) {
        listeners.add(l);
    }

    public void removeListener(InfantryBuildListener l) {
        listeners.remove(l);
    }

    private final EnumSet<EntityMovementMode> FIELD_GUN_MODES = EnumSet.of(
          EntityMovementMode.TRACKED, EntityMovementMode.WHEELED, EntityMovementMode.INF_MOTORIZED);

    private final DisplayTextField txtPrimary = new DisplayTextField();
    private final DisplayTextField txtSecondary = new DisplayTextField();
    private final DisplayTextField txtGuns = new DisplayTextField();
    private final JComboBox<Integer> cbNumSecondary = new JComboBox<>();
    private final JComboBox<Integer> cbNumGuns = new JComboBox<>();
    private final JCheckBox chkAntiMek = new JCheckBox();

    /**
     * Disposable Weapon (TO:AuE p.116, Corrected Sixth Printing): read-only display, set from the weapon table like
     * primary/secondary.
     */
    private final DisplayTextField txtDisposable = new DisplayTextField();

    private final ITechManager techManager;
    private final String fgMotiveMsg;
    private final String noneMsg;

    public CIWeaponView(ITechManager techManager, CIStructureTab structureTab) {
        this.techManager = techManager;
        ResourceBundle I18N = ResourceBundle.getBundle("megameklab.resources.Views");
        fgMotiveMsg = I18N.getString("InfantryWeaponView.txtGuns.badMotive");
        noneMsg = I18N.getString("InfantryWeaponView.none");

        // Always allow up to 20 field guns; show as invalid when invalid; this is necessary to prevent the
        // number that is shown to be different from the actual field guns that the infantry has
        for (int i = 0; i <= 20; i++) {
            cbNumGuns.addItem(i);
        }

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = STANDARD_INSETS;

        gbc.gridy = 0;
        add(createLabel(
              I18N,
              "lblPrimary",
              "InfantryWeaponView.lblPrimary.text",
              "InfantryWeaponView.lblPrimary.tooltip"
        ), gbc);
        gbc.weightx = 1;
        txtPrimary.setToolTipText(I18N.getString("InfantryWeaponView.lblPrimary.tooltip"));
        add(txtPrimary, gbc);
        txtPrimary.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                structureTab.showWeaponChoiceTable();
            }
        });

        gbc.gridy++;
        gbc.weightx = 0;
        add(Box.createVerticalStrut(8), gbc);

        gbc.gridy++;
        add(createLabel(
              I18N,
              "lblSecondary",
              "InfantryWeaponView.lblSecondary.text",
              "InfantryWeaponView.lblSecondary.tooltip"
        ), gbc);
        txtSecondary.setToolTipText(I18N.getString("InfantryWeaponView.lblSecondary.tooltip"));
        add(txtSecondary, gbc);
        txtSecondary.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                structureTab.showWeaponChoiceTable();
            }
        });

        gbc.gridy++;
        add(createLabel(
              I18N,
              "lblNumSecondary",
              "InfantryWeaponView.lblNumSecondary.text",
              "InfantryWeaponView.lblNumSecondary.tooltip"
        ), gbc);
        cbNumSecondary.setToolTipText(I18N.getString("InfantryWeaponView.lblNumSecondary.tooltip"));
        add(cbNumSecondary, gbc);
        ((JLabel) cbNumSecondary.getRenderer()).setHorizontalAlignment(SwingConstants.RIGHT);
        cbNumSecondary.addActionListener(this);

        gbc.gridy++;
        add(Box.createVerticalStrut(8), gbc);

        gbc.gridy++;
        add(createLabel(
              I18N,
              "lblGuns",
              "InfantryWeaponView.lblGuns.text",
              "InfantryWeaponView.lblGuns.tooltip"
        ), gbc);
        txtGuns.setToolTipText(I18N.getString("InfantryWeaponView.lblGuns.tooltip"));
        add(txtGuns, gbc);
        txtGuns.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                structureTab.showFieldGunChoiceTable();
            }
        });

        gbc.gridy++;
        add(createLabel(
              I18N,
              "lblNumGuns",
              "InfantryWeaponView.lblNumGuns.text",
              "InfantryWeaponView.lblNumGuns.tooltip"
        ), gbc);
        cbNumGuns.setToolTipText(I18N.getString("InfantryWeaponView.lblNumGuns.tooltip"));
        add(cbNumGuns, gbc);
        ((JLabel) cbNumGuns.getRenderer()).setHorizontalAlignment(SwingConstants.RIGHT);
        cbNumGuns.addActionListener(this);

        gbc.gridy++;
        add(Box.createVerticalStrut(8), gbc);

        gbc.gridy++;
        add(createLabel(
              I18N,
              "lblDisposable",
              "InfantryWeaponView.lblDisposable.text",
              "InfantryWeaponView.lblDisposable.tooltip"
        ), gbc);
        txtDisposable.setToolTipText(I18N.getString("InfantryWeaponView.lblDisposable.tooltip"));
        add(txtDisposable, gbc);
        txtDisposable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                structureTab.showWeaponChoiceTable();
            }
        });

        gbc.gridy++;
        add(Box.createVerticalStrut(8), gbc);

        gbc.gridy++;
        add(new JLabel(), gbc);
        chkAntiMek.setText(I18N.getString("InfantryWeaponView.chkAntiMek.text"));
        chkAntiMek.setToolTipText(I18N.getString("InfantryWeaponView.chkAntiMek.tooltip"));
        chkAntiMek.addActionListener(this);
        add(chkAntiMek, gbc);
    }

    public void setFromEntity(ConvInfantry inf) {
        if (inf.getPrimaryWeapon() != null) {
            txtPrimary.setText(InfantryUtil.trimInfantryWeaponNames(inf.getPrimaryWeapon().getName()));
        } else {
            txtPrimary.setText(noneMsg);
        }

        if (inf.getSecondaryWeapon() != null) {
            txtSecondary.setText(InfantryUtil.trimInfantryWeaponNames(inf.getSecondaryWeapon().getName()));
        } else {
            txtSecondary.setText(noneMsg);
        }

        cbNumSecondary.removeActionListener(this);
        cbNumSecondary.removeAllItems();
        cbNumSecondary.addItem(0);
        if (inf.hasSpecialization(ConvInfantry.TAG_TROOPS)) {
            cbNumSecondary.addItem(2);
        } else {
            for (int i = 1; i <= TestInfantry.maxSecondaryWeapons(inf); i++) {
                cbNumSecondary.addItem(i);
            }
        }
        cbNumSecondary.setSelectedItem(inf.getSecondaryWeaponsPerSquad());
        if (cbNumSecondary.getSelectedIndex() < 0) {
            cbNumSecondary.setSelectedIndex(0);
        }
        cbNumSecondary.addActionListener(this);

        cbNumGuns.removeActionListener(this);

        if (!inf.hasFieldWeapon()) {
            cbNumGuns.setSelectedIndex(0);
            cbNumGuns.setEnabled(false);
            if (!FIELD_GUN_MODES.contains(inf.getMovementMode())) {
                txtGuns.setText(fgMotiveMsg);
            } else {
                txtGuns.setText(noneMsg);
            }
        } else {
            cbNumGuns.setEnabled(true);
            List<Mounted<?>> fieldGuns = inf.originalFieldWeapons();
            cbNumGuns.setSelectedIndex(fieldGuns.size());
            txtGuns.setText(fieldGuns.getFirst().getName());
        }

        if (techManager.getTechLevel().ordinal() >= SimpleTechLevel.ADVANCED.ordinal()) {
            txtGuns.setEnabled(true);
            cbNumGuns.setEnabled(true);
        } else {
            txtGuns.setEnabled(false);
            cbNumGuns.setSelectedIndex(0);
            cbNumGuns.setEnabled(false);
        }

        cbNumGuns.addActionListener(this);

        chkAntiMek.removeActionListener(this);
        chkAntiMek.setSelected(inf.hasAntiMekGear());
        chkAntiMek.addActionListener(this);

        if (inf.getDisposableWeapon() != null) {
            txtDisposable.setText(InfantryUtil.trimInfantryWeaponNames(inf.getDisposableWeapon().getName()));
        } else {
            txtDisposable.setText(noneMsg);
        }
        // Disposable Weapons (TO:AuE p.116, Corrected Sixth Printing) are Advanced; only editable at Advanced tech
        // level or higher.
        txtDisposable.setEnabled(techManager.getTechLevel().ordinal() >= SimpleTechLevel.ADVANCED.ordinal());
    }

    private int selectedFieldGunCount() {
        return (int) Objects.requireNonNullElse(cbNumGuns.getSelectedItem(), 0);
    }

    private int selectedSecondaryWeaponCount() {
        return (int) Objects.requireNonNullElse(cbNumSecondary.getSelectedItem(), 0);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cbNumSecondary) {
            listeners.forEach(l -> l.numSecondaryChanged(selectedSecondaryWeaponCount()));

        } else if (e.getSource() == cbNumGuns) {
            listeners.forEach(l -> l.numFieldGunsChanged(selectedFieldGunCount()));

        } else if (e.getSource() == chkAntiMek) {
            listeners.forEach(l -> l.antiMekChanged(chkAntiMek.isSelected()));
        }
    }
}
