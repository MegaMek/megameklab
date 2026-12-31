/*
 * Copyright (C) 2019-2026 The MegaMek Team. All Rights Reserved.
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
package megameklab.ui.supportVehicle;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import megamek.client.ui.util.DisplayTextField;
import megamek.common.bays.Bay;
import megamek.common.bays.CrewQuartersCargoBay;
import megamek.common.bays.EjectionSeatCargoBay;
import megamek.common.bays.FirstClassQuartersCargoBay;
import megamek.common.bays.PillionSeatCargoBay;
import megamek.common.bays.SecondClassQuartersCargoBay;
import megamek.common.bays.StandardSeatCargoBay;
import megamek.common.bays.SteerageQuartersCargoBay;
import megamek.common.compute.Compute;
import megamek.common.equipment.Transporter;
import megamek.common.units.Entity;
import megamek.common.units.EntityWeightClass;
import megamek.common.verifier.TestSupportVehicle;
import megameklab.ui.generalUnit.BuildView;
import megameklab.ui.listeners.SVBuildListener;

/**
 * Panel for adding crew seating and optional quarters
 */
public class SVCrewView extends BuildView implements ChangeListener {
    private final ResourceBundle I18N = ResourceBundle.getBundle("megameklab.resources.Views");

    private final List<SVBuildListener> listeners = new CopyOnWriteArrayList<>();

    public void addListener(SVBuildListener l) {
        listeners.add(l);
    }

    public void removeListener(SVBuildListener l) {
        listeners.remove(l);
    }

    private final DisplayTextField txtReqBaseCrew = new DisplayTextField();
    private final DisplayTextField txtReqGunners = new DisplayTextField();
    private final DisplayTextField txtReqOther = new DisplayTextField();
    private final DisplayTextField txtReqOfficers = new DisplayTextField();
    private final DisplayTextField txtTotalMinCrew = new DisplayTextField();
    private final JLabel lblSeatingHeader = new JLabel(
          I18N.getString("SVCrewView.lblSeatingHeader.extraSeats"),
          SwingConstants.RIGHT
    );
    private final JLabel lblPodSeating =  new JLabel(
          I18N.getString("SVCrewView.lblPod.text"),
          SwingConstants.CENTER
    );
    private final JLabel lblFixedQuarters = new JLabel(
          I18N.getString("SVCrewView.lblFixed.text"),
          SwingConstants.CENTER
    );
    private final JLabel lblPodQuarters = new JLabel(
          I18N.getString("SVCrewView.lblPod.text"),
          SwingConstants.CENTER
    );
    private final JLabel lblQuartersWeight = new JLabel(
          I18N.getString("SVCrewView.lblQuartersWeight.text"),
          SwingConstants.CENTER
    );
    private final JLabel lblQuartersSlots = new JLabel(
          I18N.getString("SVCrewView.lblQuartersSlots.text"),
          SwingConstants.CENTER
    );

    private final JSpinner spnStandardSeats = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnStandardSeatsPod = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final DisplayTextField txtStdSeatWeight = new DisplayTextField();
    private final JSpinner spnPillionSeats = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnPillionSeatsPod = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final DisplayTextField txtPillionWeight = new DisplayTextField();
    private final JLabel lblEjectionSeats = createLabel(
          I18N,
          "lblEjectionSeats",
          "SVCrewView.spnEjectionSeats.text",
          "SVCrewView.spnEjectionSeats.tooltip"
    );
    private final JSpinner spnEjectionSeats = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnEjectionSeatsPod = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final DisplayTextField txtEjectionWeight = new DisplayTextField();

    private final JLabel lblQuarters = new JLabel(
          I18N.getString("SVCrewView.lblQuarters.text"),
          SwingConstants.RIGHT
    );
    private final JLabel lblFirstClass = createLabel(
          I18N,
          "lblFirstClass",
          "SVCrewView.spnFirstClass.text",
          "SVCrewView.spnFirstClass.tooltip"
    );
    private final JSpinner spnFirstClass = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnFirstClassPod = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final DisplayTextField txtFirstClassWeight = new DisplayTextField();
    private final DisplayTextField txtFirstClassSlots = new DisplayTextField();
    private final JLabel lblSecondClass = createLabel(
          I18N,
          "lblSecondClass",
          "SVCrewView.spnSecondClass.text",
          "SVCrewView.spnSecondClass.tooltip"
    );
    private final JSpinner spnSecondClass = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnSecondClassPod = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final DisplayTextField txtSecondClassWeight = new DisplayTextField();
    private final DisplayTextField txtSecondClassSlots = new DisplayTextField();
    private final JLabel lblCrewQuarters = createLabel(
          I18N,
          "lblCrewQuarters",
          "SVCrewView.spnCrewQuarters.text",
          "SVCrewView.spnCrewQuarters.tooltip"
    );
    private final JSpinner spnCrewQuarters = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnCrewQuartersPod = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final DisplayTextField txtCrewQuartersWeight = new DisplayTextField();
    private final DisplayTextField txtCrewQuartersSlots = new DisplayTextField();
    private final JLabel lblSteerage = createLabel(
          I18N,
          "lblSteerage",
          "SVCrewView.spnSteerage.text",
          "SVCrewView.spnSteerage.tooltip"
    );
    private final JSpinner spnSteerage = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final JSpinner spnSteeragePod = new JSpinner(new SpinnerNumberModel(0, 0, null, 1));
    private final DisplayTextField txtSteerageWeight = new DisplayTextField();
    private final DisplayTextField txtSteerageSlots = new DisplayTextField();

    public SVCrewView() {
        initUi();
    }

    private void initUi() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = STANDARD_INSETS;

        gbc.gridx = 0;
        add(new JLabel(I18N.getString("SVCrewView.lblMinimumCrew.text"), SwingConstants.RIGHT), gbc);
        add(createLabel(
              I18N,
              "lblReqBaseCrew",
              "SVCrewView.lblReqBaseCrew.text",
              "SVCrewView.lblReqBaseCrew.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblReqGunners",
              "SVCrewView.lblReqGunners.text",
              "SVCrewView.lblReqGunners.tooltip"
        ), gbc);
        add(lblSeatingHeader, gbc);
        add(createLabel(
              I18N,
              "lblStandardSeats",
              "SVCrewView.spnStandardSeats.text",
              "SVCrewView.spnStandardSeats.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblPillionSeats",
              "SVCrewView.spnPillionSeats.text",
              "SVCrewView.spnPillionSeats.tooltip"
        ), gbc);
        add(lblEjectionSeats, gbc);
        add(Box.createVerticalStrut(8), gbc);
        add(lblQuarters, gbc);
        add(lblFirstClass, gbc);
        add(lblCrewQuarters, gbc);
        add(lblSecondClass, gbc);
        add(lblSteerage, gbc);

        gbc.gridx++;
        gbc.weightx = 1;
        add(new JLabel(), gbc);
        txtReqBaseCrew.setToolTipText(I18N.getString("SVCrewView.lblReqBaseCrew.tooltip"));
        txtReqBaseCrew.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtReqBaseCrew, gbc);
        txtReqGunners.setToolTipText(I18N.getString("SVCrewView.lblReqGunners.tooltip"));
        txtReqGunners.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtReqGunners, gbc);
        add(new JLabel(I18N.getString("SVCrewView.lblFixed.text"),  SwingConstants.CENTER), gbc);
        spnStandardSeats.setToolTipText(I18N.getString("SVCrewView.spnStandardSeats.tooltip"));
        add(spnStandardSeats, gbc);
        spnStandardSeats.addChangeListener(this);
        spnPillionSeats.setToolTipText(I18N.getString("SVCrewView.spnPillionSeats.tooltip"));
        add(spnPillionSeats, gbc);
        spnPillionSeats.addChangeListener(this);
        spnEjectionSeats.setToolTipText(I18N.getString("SVCrewView.spnEjectionSeats.tooltip"));
        add(spnEjectionSeats, gbc);
        spnEjectionSeats.addChangeListener(this);
        gbc.gridy = 8;
        add(lblFixedQuarters, gbc);
        gbc.gridy = GridBagConstraints.RELATIVE;
        spnFirstClass.setToolTipText(I18N.getString("SVCrewView.spnFirstClass.tooltip"));
        add(spnFirstClass, gbc);
        spnFirstClass.addChangeListener(this);
        spnCrewQuarters.setToolTipText(I18N.getString("SVCrewView.spnCrewQuarters.tooltip"));
        add(spnCrewQuarters, gbc);
        spnCrewQuarters.addChangeListener(this);
        spnSecondClass.setToolTipText(I18N.getString("SVCrewView.spnSecondClass.tooltip"));
        add(spnSecondClass, gbc);
        spnSecondClass.addChangeListener(this);
        spnSteerage.setToolTipText(I18N.getString("SVCrewView.spnSteerage.tooltip"));
        add(spnSteerage, gbc);
        spnSteerage.addChangeListener(this);

        gbc.gridx++;
        add(createLabel(
              I18N,
              "lblReqOfficers",
              "SVCrewView.lblReqOfficers.text",
              "SVCrewView.lblReqOfficers.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblReqOther",
              "SVCrewView.lblReqOther.text",
              "SVCrewView.lblReqOther.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblTotalMinCrew",
              "SVCrewView.lblTotalMinCrew.text"
        ), gbc);
        add(lblPodSeating, gbc);
        spnStandardSeatsPod.setToolTipText(I18N.getString("SVCrewView.spnStandardSeats.tooltip"));
        add(spnStandardSeatsPod, gbc);
        spnStandardSeatsPod.addChangeListener(this);
        spnPillionSeatsPod.setToolTipText(I18N.getString("SVCrewView.spnPillionSeats.tooltip"));
        add(spnPillionSeatsPod, gbc);
        spnPillionSeatsPod.addChangeListener(this);
        spnEjectionSeatsPod.setToolTipText(I18N.getString("SVCrewView.spnEjectionSeats.tooltip"));
        add(spnEjectionSeatsPod, gbc);
        spnEjectionSeatsPod.addChangeListener(this);
        gbc.gridy = 8;
        add(lblPodQuarters, gbc);
        gbc.gridy = GridBagConstraints.RELATIVE;
        spnFirstClassPod.setToolTipText(I18N.getString("SVCrewView.spnFirstClass.tooltip"));
        add(spnFirstClassPod, gbc);
        spnFirstClassPod.addChangeListener(this);
        spnCrewQuartersPod.setToolTipText(I18N.getString("SVCrewView.spnCrewQuarters.tooltip"));
        add(spnCrewQuartersPod, gbc);
        spnCrewQuartersPod.addChangeListener(this);
        spnSecondClassPod.setToolTipText(I18N.getString("SVCrewView.spnSecondClass.tooltip"));
        add(spnSecondClassPod, gbc);
        spnSecondClassPod.addChangeListener(this);
        spnSteeragePod.setToolTipText(I18N.getString("SVCrewView.spnSteerage.tooltip"));
        add(spnSteeragePod, gbc);
        spnSteeragePod.addChangeListener(this);

        gbc.gridx++;
        txtReqOfficers.setToolTipText(I18N.getString("SVCrewView.lblReqOfficers.tooltip"));
        txtReqOfficers.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtReqOfficers, gbc);
        txtReqOther.setToolTipText(I18N.getString("SVCrewView.lblReqOther.tooltip"));
        txtReqOther.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtReqOther, gbc);
        txtTotalMinCrew.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtTotalMinCrew, gbc);
        add(new JLabel( I18N.getString("SVCrewView.lblSeatingWeight.text"), SwingConstants.CENTER), gbc);
        txtStdSeatWeight.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtStdSeatWeight, gbc);
        txtPillionWeight.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtPillionWeight, gbc);
        txtEjectionWeight.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtEjectionWeight, gbc);
        gbc.gridy = 8;
        add(lblQuartersWeight, gbc);
        gbc.gridy = GridBagConstraints.RELATIVE;
        txtFirstClassWeight.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtFirstClassWeight, gbc);
        txtCrewQuartersWeight.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtCrewQuartersWeight, gbc);
        txtSecondClassWeight.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtSecondClassWeight, gbc);
        txtSteerageWeight.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtSteerageWeight, gbc);

        gbc.gridx++;
        gbc.gridy = 8;
        add(lblQuartersSlots, gbc);
        gbc.gridy = GridBagConstraints.RELATIVE;
        txtFirstClassSlots.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtFirstClassSlots, gbc);
        txtCrewQuartersSlots.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtCrewQuartersSlots, gbc);
        txtSecondClassSlots.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtSecondClassSlots, gbc);
        txtSteerageSlots.setHorizontalAlignment(SwingConstants.RIGHT);
        add(txtSteerageSlots, gbc);
    }

    public void setFromEntity(Entity entity) {
        final int total = Compute.getFullCrewSize(entity);
        final int base = Compute.getSVBaseCrewNeeds(entity);
        final int gunners = Compute.getTotalGunnerNeeds(entity);
        final int other = Compute.getAdditionalNonGunner(entity);
        txtReqBaseCrew.setText(String.valueOf(base));
        txtReqGunners.setText(String.valueOf(gunners));
        txtReqOther.setText(String.valueOf(other));
        txtReqOfficers.setText(String.valueOf(total - base - gunners - other));
        txtTotalMinCrew.setText(String.valueOf(total));

        int stdSeats = 0;
        int pillion = 0;
        int ejection = 0;
        int podStdSeats = 0;
        int podPillion = 0;
        int podEjection = 0;
        int firstClass = 0;
        int secondClass = 0;
        int crewQuarters = 0;
        int steerage = 0;
        int podFirstClass = 0;
        int podSecondClass = 0;
        int podCrewQuarters = 0;
        int podSteerage = 0;
        double firstClassWeight = 0.0;
        double secondClassWeight = 0.0;
        double crewQuartersWeight = 0.0;
        double steerageWeight = 0.0;
        for (Transporter t : entity.getTransports()) {
            if (t instanceof PillionSeatCargoBay) {
                if (entity.isPodMountedTransport(t)) {
                    podPillion += (int) Math.round(((Bay) t).getCapacity());
                } else {
                    pillion += (int) Math.round(((Bay) t).getCapacity());
                }
            } else if (t instanceof EjectionSeatCargoBay) {
                if (entity.isPodMountedTransport(t)) {
                    podEjection += (int) Math.round(((Bay) t).getCapacity());
                } else {
                    ejection += (int) Math.round(((Bay) t).getCapacity());
                }
            } else if (t instanceof StandardSeatCargoBay) {
                if (entity.isPodMountedTransport(t)) {
                    podStdSeats += (int) Math.round(((Bay) t).getCapacity());
                } else {
                    stdSeats += (int) Math.round(((Bay) t).getCapacity());
                }
            } else if (t instanceof FirstClassQuartersCargoBay) {
                if (entity.isPodMountedTransport(t)) {
                    podFirstClass += (int) Math.round(((Bay) t).getCapacity());
                } else {
                    firstClass += (int) Math.round(((Bay) t).getCapacity());
                }
                firstClassWeight += ((Bay) t).getWeight();
            } else if (t instanceof SecondClassQuartersCargoBay) {
                if (entity.isPodMountedTransport(t)) {
                    podSecondClass += (int) Math.round(((Bay) t).getCapacity());
                } else {
                    secondClass += (int) Math.round(((Bay) t).getCapacity());
                }
                secondClassWeight += ((Bay) t).getWeight();
            } else if (t instanceof CrewQuartersCargoBay) {
                if (entity.isPodMountedTransport(t)) {
                    podCrewQuarters += (int) Math.round(((Bay) t).getCapacity());
                } else {
                    crewQuarters += (int) Math.round(((Bay) t).getCapacity());
                }
                crewQuartersWeight += ((Bay) t).getWeight();
            } else if (t instanceof SteerageQuartersCargoBay) {
                if (entity.isPodMountedTransport(t)) {
                    podSteerage += (int) Math.round(((Bay) t).getCapacity());
                } else {
                    steerage += (int) Math.round(((Bay) t).getCapacity());
                }
                steerageWeight += ((Bay) t).getWeight();
            }
        }

        if ((entity.getWeightClass() == EntityWeightClass.WEIGHT_SMALL_SUPPORT)
              || entity.getMovementMode().isVTOL()
              || entity.isAero()) {
            lblEjectionSeats.setEnabled(true);
            spnEjectionSeats.setEnabled(true);
            spnEjectionSeatsPod.setEnabled(entity.isOmni());
            txtEjectionWeight.setEnabled(true);
        } else {
            lblEjectionSeats.setEnabled(false);
            spnEjectionSeats.setEnabled(false);
            spnEjectionSeatsPod.setEnabled(false);
            txtEjectionWeight.setEnabled(false);
        }

        if (entity.getWeightClass() == EntityWeightClass.WEIGHT_SMALL_SUPPORT) {
            lblQuarters.setEnabled(false);
            lblFixedQuarters.setEnabled(false);
            lblQuartersWeight.setEnabled(false);
            lblQuartersSlots.setEnabled(false);
            lblFirstClass.setEnabled(false);
            spnFirstClass.setEnabled(false);
            txtFirstClassWeight.setEnabled(false);
            txtFirstClassSlots.setEnabled(false);
            lblSecondClass.setEnabled(false);
            spnSecondClass.setEnabled(false);
            txtSecondClassWeight.setEnabled(false);
            txtSecondClassSlots.setEnabled(false);
            lblCrewQuarters.setEnabled(false);
            spnCrewQuarters.setEnabled(false);
            txtCrewQuartersWeight.setEnabled(false);
            txtCrewQuartersSlots.setEnabled(false);
            lblSteerage.setEnabled(false);
            spnSteerage.setEnabled(false);
            txtSteerageWeight.setEnabled(false);
            txtSteerageSlots.setEnabled(false);
        } else {
            lblQuarters.setEnabled(true);
            lblFixedQuarters.setEnabled(true);
            lblQuartersWeight.setEnabled(true);
            lblQuartersSlots.setEnabled(true);
            lblFirstClass.setEnabled(true);
            spnFirstClass.setEnabled(true);
            txtFirstClassWeight.setEnabled(true);
            txtFirstClassSlots.setEnabled(true);
            lblSecondClass.setEnabled(true);
            spnSecondClass.setEnabled(true);
            txtSecondClassWeight.setEnabled(true);
            txtSecondClassSlots.setEnabled(true);
            lblCrewQuarters.setEnabled(true);
            spnCrewQuarters.setEnabled(true);
            txtCrewQuartersWeight.setEnabled(true);
            txtCrewQuartersSlots.setEnabled(true);
            lblSteerage.setEnabled(true);
            spnSteerage.setEnabled(true);
            txtSteerageWeight.setEnabled(true);
            txtSteerageSlots.setEnabled(true);
        }

        if (entity.isOmni()) {
            lblPodSeating.setEnabled(true);
            spnStandardSeatsPod.setEnabled(true);
            spnPillionSeatsPod.setEnabled(true);
        } else {
            lblPodSeating.setEnabled(false);
            spnStandardSeatsPod.setEnabled(false);
            spnPillionSeatsPod.setEnabled(false);
        }

        if (entity.getWeightClass() == EntityWeightClass.WEIGHT_SMALL_SUPPORT || !entity.isOmni()) {
            lblPodQuarters.setEnabled(false);
            spnFirstClassPod.setEnabled(false);
            spnSecondClassPod.setEnabled(false);
            spnCrewQuartersPod.setEnabled(false);
            spnSteeragePod.setEnabled(false);
        } else {
            lblPodQuarters.setEnabled(true);
            spnFirstClassPod.setEnabled(true);
            spnSecondClassPod.setEnabled(true);
            spnCrewQuartersPod.setEnabled(true);
            spnSteeragePod.setEnabled(true);
        }

        spnStandardSeats.removeChangeListener(this);
        spnPillionSeats.removeChangeListener(this);
        spnEjectionSeats.removeChangeListener(this);
        spnFirstClass.removeChangeListener(this);
        spnSecondClass.removeChangeListener(this);
        spnCrewQuarters.removeChangeListener(this);
        spnSteerage.removeChangeListener(this);
        spnStandardSeats.setValue(stdSeats);
        spnStandardSeatsPod.setValue(podStdSeats);
        spnPillionSeats.setValue(pillion);
        spnPillionSeatsPod.setValue(podPillion);
        spnEjectionSeats.setValue(ejection);
        spnEjectionSeatsPod.setValue(podEjection);
        spnFirstClass.setValue(firstClass);
        spnFirstClassPod.setValue(podFirstClass);
        spnSecondClass.setValue(secondClass);
        spnSecondClassPod.setValue(podSecondClass);
        spnCrewQuarters.setValue(crewQuarters);
        spnCrewQuartersPod.setValue(podCrewQuarters);
        spnSteerage.setValue(steerage);
        spnSteeragePod.setValue(podSteerage);
        spnStandardSeats.addChangeListener(this);
        spnPillionSeats.addChangeListener(this);
        spnEjectionSeats.addChangeListener(this);
        spnFirstClass.addChangeListener(this);
        spnSecondClass.addChangeListener(this);
        spnCrewQuarters.addChangeListener(this);
        spnSteerage.addChangeListener(this);
        // If the current seating is not enough to meet minimum crew requirements, add standard combat seats
        if (entity.getWeightClass() == EntityWeightClass.WEIGHT_SMALL_SUPPORT) {
            lblSeatingHeader.setText(I18N.getString("SVCrewView.lblSeatingHeader.allSeats"));
            // If the current seating is not enough to meet minimum crew requirements, add standard combat seats
            if (stdSeats + pillion + ejection < total) {
                stdSeats = total - pillion - ejection;
                spnStandardSeats.setValue(stdSeats);
            }
        } else {
            lblSeatingHeader.setText(I18N.getString("SVCrewView.lblSeatingHeader.extraSeats"));
        }

        txtStdSeatWeight.setText(String.valueOf((stdSeats + podStdSeats) * 75));
        txtPillionWeight.setText(String.valueOf((pillion + podPillion) * 25));
        txtEjectionWeight.setText(String.valueOf((ejection + podEjection) * 100));
        txtFirstClassWeight.setText(String.valueOf(firstClassWeight));
        txtSecondClassWeight.setText(String.valueOf(secondClassWeight));
        txtCrewQuartersWeight.setText(String.valueOf(crewQuartersWeight));
        txtSteerageWeight.setText(String.valueOf(steerageWeight));
        int[] extraQuarters = TestSupportVehicle.extraCrewQuartersCount(entity);
        txtFirstClassSlots.setText(String.valueOf((int) Math.ceil(extraQuarters[TestSupportVehicle.INDEX_FIRST_CLASS]
              / 5.0)));
        txtSecondClassSlots.setText(String.valueOf((int) Math.ceil(extraQuarters[TestSupportVehicle.INDEX_SECOND_CLASS]
              / 20.0)));
        txtCrewQuartersSlots.setText(String.valueOf((int) Math.ceil(extraQuarters[TestSupportVehicle.INDEX_STD_CREW]
              / 20.0)));
        txtSteerageSlots.setText(String.valueOf((int) Math.ceil(extraQuarters[TestSupportVehicle.INDEX_STEERAGE]
              / 50.0)));
    }

    /**
     * Convenience method to get the value of a spinner for integers which returns 0 if the value is null.
     *
     * @param spinner A spinner for integer values
     *
     * @return The spinner's value, or 0 if the value is null.
     *
     * @throws ClassCastException If the spinner's value is not an {@link Integer}
     */
    private int getSpinnerValue(JSpinner spinner) {
        Integer val = (Integer) spinner.getValue();
        return Objects.requireNonNullElse(val, 0);
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if ((e.getSource() == spnStandardSeats)
              || (e.getSource() == spnStandardSeatsPod)
              || (e.getSource() == spnPillionSeats)
              || (e.getSource() == spnPillionSeatsPod)
              || (e.getSource() == spnEjectionSeats)
              || (e.getSource() == spnEjectionSeatsPod)) {
            listeners.forEach(l -> l.setSeating(getSpinnerValue(spnStandardSeats),
                  getSpinnerValue(spnStandardSeatsPod), getSpinnerValue(spnPillionSeats),
                  getSpinnerValue(spnPillionSeatsPod), getSpinnerValue(spnEjectionSeats),
                  getSpinnerValue(spnEjectionSeatsPod)));
        } else if ((e.getSource() == spnFirstClass)
              || (e.getSource() == spnFirstClassPod)
              || (e.getSource() == spnSecondClass)
              || (e.getSource() == spnSecondClassPod)
              || (e.getSource() == spnCrewQuarters)
              || (e.getSource() == spnCrewQuartersPod)
              || (e.getSource() == spnSteerage)
              || (e.getSource() == spnSteeragePod)) {
            listeners.forEach(l -> l.setQuarters(getSpinnerValue(spnFirstClass),
                  getSpinnerValue(spnFirstClassPod), getSpinnerValue(spnSecondClass),
                  getSpinnerValue(spnSecondClassPod), getSpinnerValue(spnCrewQuarters),
                  getSpinnerValue(spnCrewQuartersPod), getSpinnerValue(spnSteerage),
                  getSpinnerValue(spnSteeragePod)));
        }
    }
}
