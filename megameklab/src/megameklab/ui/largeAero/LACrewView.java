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
 * MechWarrior Copyright Microsoft Corporation. MegaMek was created under
 * Microsoft's "Game Content Usage Rules"
 * <https://www.xbox.com/en-US/developers/rules> and it is not endorsed by or
 * affiliated with Microsoft.
 */
package megameklab.ui.largeAero;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import megamek.client.ui.util.DisplayTextField;
import megamek.common.battleArmor.BattleArmor;
import megamek.common.interfaces.ITechManager;
import megamek.common.units.Aero;
import megamek.common.units.EntityWeightClass;
import megamek.common.units.SmallCraft;
import megamek.common.verifier.TestAero;
import megamek.common.verifier.TestSmallCraft;
import megameklab.ui.generalUnit.BuildView;
import megameklab.ui.listeners.AeroVesselBuildListener;

/**
 * Structure tab panel for setting crew levels and quarters, as well as lifeboats and escape pods.
 *
 * @author Neoancient
 */
public class LACrewView extends BuildView implements ActionListener, ChangeListener {
    private final List<AeroVesselBuildListener> listeners = new CopyOnWriteArrayList<>();

    private static final ResourceBundle I18N = ResourceBundle.getBundle("megameklab.resources.Views");

    public void addListener(AeroVesselBuildListener l) {
        listeners.add(l);
    }

    public void removeListener(AeroVesselBuildListener l) {
        listeners.remove(l);
    }

    private final JSpinner spnOfficers = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    // A maximum of 9999 is used to give the spinners enough width
    private final JSpinner spnBaseCrew = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JSpinner spnGunners = new JSpinner(new SpinnerNumberModel(1, 1, null, 1));
    private final DisplayTextField lblBayPersonnel = new DisplayTextField();
    private final JSpinner spnMarines = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnBAMarines = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final DisplayTextField lblTotalCrew = new DisplayTextField();
    private final JSpinner spnPassengers = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnQuartersStandard = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnQuartersFirstClass = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));
    private final JSpinner spnQuartersSecondClass = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnQuartersSteerage = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnLifeboats = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnEscapePods = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JButton btnAssignQuarters = new JButton();
    private final JButton btnAssignLifeboats = new JButton();
    private final JButton btnAssignEscapePods = new JButton();

    private final JLabel lblBAMarines = createLabel(
          I18N,
          "lblBAMarines",
          "AerospaceCrewView.spnBAMarines.text"
    );
    private final ITechManager techManager;
    private boolean ignoreChangeEvents = false;

    public LACrewView(ITechManager techManager) {
        this.techManager = techManager;
        initUI();
    }

    public void initUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = STANDARD_INSETS;

        gbc.gridx = 0;
        add(createLabel(
              I18N,
              "lblBaseCrew",
              "AerospaceCrewView.spnBaseCrew.text"
        ), gbc);
        add(createLabel(
              I18N,
              "lblGunners",
              "AerospaceCrewView.spnGunners.text"
        ), gbc);
        add(createLabel(
              I18N,
              "lblTotalCrew",
              "AerospaceCrewView.lblTotalCrew.text",
              "AerospaceCrewView.lblTotalCrew.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblOfficers",
              "AerospaceCrewView.spnOfficers.text"
        ), gbc);
        add(createLabel(
              I18N,
              "lblBayPersonnel",
              "AerospaceCrewView.lblBayPersonnel.text"
        ), gbc);
        add(createLabel(
              I18N,
              "lblPassengers",
              "AerospaceCrewView.spnPassengers.text"
        ), gbc);
        add(createLabel(
              I18N,
              "lblMarines",
              "AerospaceCrewView.spnMarines.text"
        ), gbc);
        add(lblBAMarines, gbc);

        gbc.gridx++;
        gbc.weightx = 1;
        add(spnBaseCrew, gbc);
        spnBaseCrew.addChangeListener(this);
        add(spnGunners, gbc);
        spnGunners.addChangeListener(this);
        lblTotalCrew.setToolTipText(I18N.getString("AerospaceCrewView.lblTotalCrew.tooltip"));
        add(lblTotalCrew, gbc);
        lblTotalCrew.setHorizontalAlignment(SwingConstants.RIGHT);
        add(spnOfficers, gbc);
        spnOfficers.addChangeListener(this);
        add(lblBayPersonnel, gbc);
        lblBayPersonnel.setHorizontalAlignment(SwingConstants.RIGHT);
        add(spnPassengers, gbc);
        spnPassengers.addChangeListener(this);
        add(spnMarines, gbc);
        spnMarines.addChangeListener(this);
        add(spnBAMarines, gbc);
        spnBAMarines.addChangeListener(this);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        btnAssignLifeboats.setText(I18N.getString("AerospaceCrewView.btnAssignLifeboats.text"));
        btnAssignLifeboats.setToolTipText(I18N.getString("AerospaceCrewView.btnAssignLifeboats.tooltip"));
        add(btnAssignLifeboats, gbc);
        btnAssignLifeboats.addActionListener(this);

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        add(new JLabel(), gbc);
        gbc.gridy = GridBagConstraints.RELATIVE;
        add(createLabel(
              I18N,
              "lblQuartersFirstClass",
              "AerospaceCrewView.spnQuartersFirstClass.text"
        ), gbc);
        add(createLabel(
              I18N,
              "lblQuartersStandard",
              "AerospaceCrewView.spnQuartersStandard.text"
        ), gbc);
        add(createLabel(
              I18N,
              "lblQuartersSecondClass",
              "AerospaceCrewView.spnQuartersSecondClass.text"
        ), gbc);
        add(createLabel(
              I18N,
              "lblQuartersSteerage",
              "AerospaceCrewView.spnQuartersSteerage.text"
        ), gbc);
        gbc.weightx = 1;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        btnAssignQuarters.setText(I18N.getString("AerospaceCrewView.btnAssignQuarters.text"));
        btnAssignQuarters.setToolTipText(I18N.getString("AerospaceCrewView.btnAssignQuarters.tooltip"));
        add(btnAssignQuarters, gbc);
        btnAssignQuarters.addActionListener(this);

        gbc.gridx++;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        add(new JLabel(
              I18N.getString("AerospaceCrewView.lblQuarters.text"),
              SwingConstants.CENTER
        ), gbc);
        gbc.gridy = GridBagConstraints.RELATIVE;
        add(spnQuartersFirstClass, gbc);
        spnQuartersFirstClass.addChangeListener(this);
        add(spnQuartersStandard, gbc);
        spnQuartersStandard.addChangeListener(this);
        add(spnQuartersSecondClass, gbc);
        spnQuartersSecondClass.addChangeListener(this);
        add(spnQuartersSteerage, gbc);
        spnQuartersSteerage.addChangeListener(this);

        gbc.gridx = 2;
        gbc.gridy = 6;
        gbc.weightx = 0;
        add(createLabel(
              I18N,
              "lblLifeBoats",
              "AerospaceCrewView.spnLifeboats.text"
        ), gbc);
        gbc.gridy = GridBagConstraints.RELATIVE;
        add(createLabel(
              I18N,
              "lblEscapePods",
              "AerospaceCrewView.spnEscapePods.text"
        ), gbc);

        gbc.gridx++;
        gbc.gridy = 6;
        gbc.weightx = 1;
        add(spnLifeboats, gbc);
        spnLifeboats.addChangeListener(this);
        gbc.gridy = GridBagConstraints.RELATIVE;
        add(spnEscapePods, gbc);
        spnEscapePods.addChangeListener(this);

        gbc.gridx = 2;
        gbc.gridy = 8;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        btnAssignEscapePods.setText(I18N.getString("AerospaceCrewView.btnAssignEscapePods.text"));
        btnAssignEscapePods.setToolTipText(I18N.getString("AerospaceCrewView.btnAssignEscapePods.tooltip"));
        add(btnAssignEscapePods, gbc);
        btnAssignEscapePods.addActionListener(this);
    }

    public void setFromEntity(Aero aero) {
        boolean requiresMinimumCrew = !(aero instanceof SmallCraft)
              || TestSmallCraft.requiresMinimumCrewAndQuarters((SmallCraft) aero);
        int minGunners = requiresMinimumCrew ? TestAero.requiredGunners(aero) : 0;
        int minBase = requiresMinimumCrew ? TestAero.minimumBaseCrew(aero) : 1;
        int minOfficers = requiresMinimumCrew ? TestAero.requiredOfficers(aero) : 0;
        int nonBay = aero.getNCrew() - aero.getBayPersonnel();
        ((SpinnerNumberModel) spnBaseCrew.getModel()).setMinimum(minBase);
        ((SpinnerNumberModel) spnGunners.getModel()).setMinimum(minGunners);
        ((SpinnerNumberModel) spnOfficers.getModel()).setMinimum(minOfficers);

        ignoreChangeEvents = true;
        spnBaseCrew.setValue(nonBay - aero.getNGunners());
        spnGunners.setValue(aero.getNGunners());
        spnOfficers.setValue(aero.getNOfficers());
        lblTotalCrew.setText(String.valueOf(nonBay));
        lblBayPersonnel.setText(String.valueOf(aero.getBayPersonnel()));
        spnPassengers.setValue(aero.getNPassenger());
        spnMarines.setValue(aero.getNMarines());

        if (techManager.isLegal(BattleArmor.getConstructionTechAdvancement(EntityWeightClass.WEIGHT_MEDIUM))) {
            spnBAMarines.setValue(aero.getNBattleArmor());
            lblBAMarines.setEnabled(true);
            spnBAMarines.setEnabled(true);
        } else {
            spnBAMarines.setValue(0);
            lblBAMarines.setEnabled(false);
            spnBAMarines.setEnabled(false);
        }

        Map<TestAero.Quarters, Integer> sizes = TestAero.Quarters.getQuartersByType(aero);
        spnQuartersFirstClass.setValue(sizes.getOrDefault(TestAero.Quarters.FIRST_CLASS, 0));
        spnQuartersStandard.setValue(sizes.getOrDefault(TestAero.Quarters.STANDARD, 0));
        spnQuartersSecondClass.setValue(sizes.getOrDefault(TestAero.Quarters.SECOND_CLASS, 0));
        spnQuartersSteerage.setValue(sizes.getOrDefault(TestAero.Quarters.STEERAGE, 0));

        spnLifeboats.setValue(aero.getLifeBoats());
        spnEscapePods.setValue(aero.getEscapePods());
        ignoreChangeEvents = false;

        // If we do not meet the minimum, set the values and trigger an event that will update the vessel.
        if (requiresMinimumCrew && (aero.getNGunners() < minGunners)) {
            spnGunners.setValue(minGunners);
        }
        if (requiresMinimumCrew && (nonBay - aero.getNGunners() < minBase)) {
            spnBaseCrew.setValue(minBase);
        }

        if (requiresMinimumCrew && (aero.getNOfficers() < minOfficers)) {
            spnOfficers.setValue(minOfficers);
        }
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if (!ignoreChangeEvents) {
            if (e.getSource() == spnBaseCrew) {
                listeners.forEach(l -> l.baseCrewChanged((Integer) spnBaseCrew.getValue()));
            } else if (e.getSource() == spnOfficers) {
                listeners.forEach(l -> l.officersChanged((Integer) spnOfficers.getValue()));
            } else if (e.getSource() == spnGunners) {
                listeners.forEach(l -> l.gunnersChanged((Integer) spnGunners.getValue()));
            } else if (e.getSource() == spnPassengers) {
                listeners.forEach(l -> l.passengersChanged((Integer) spnPassengers.getValue()));
            } else if (e.getSource() == spnMarines) {
                listeners.forEach(l -> l.marinesChanged((Integer) spnMarines.getValue()));
            } else if (e.getSource() == spnBAMarines) {
                listeners.forEach(l -> l.baMarinesChanged((Integer) spnBAMarines.getValue()));
            } else if ((e.getSource() == spnLifeboats)
                  || (e.getSource() == spnEscapePods)) {
                listeners.forEach(l -> l.escapeChanged((Integer) spnLifeboats.getValue(),
                      (Integer) spnEscapePods.getValue()));
            } else {
                listeners.forEach(l -> l.quartersChanged(
                      (Integer) spnQuartersFirstClass.getValue(),
                      (Integer) spnQuartersStandard.getValue(),
                      (Integer) spnQuartersSecondClass.getValue(),
                      (Integer) spnQuartersSteerage.getValue()));
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAssignQuarters) {
            listeners.forEach(AeroVesselBuildListener::autoAssignQuarters);
        } else if (e.getSource() == btnAssignLifeboats) {
            listeners.forEach(AeroVesselBuildListener::autoAssignLifeboats);
        } else if (e.getSource() == btnAssignEscapePods) {
            listeners.forEach(AeroVesselBuildListener::autoAssignEscapePods);
        }
    }
}
