/*
 * Copyright (C) 2022-2026 The MegaMek Team. All Rights Reserved.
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
package megameklab.ui.mek;

import static megamek.common.equipment.EquipmentTypeLookup.LAM_FUEL_TANK;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import megamek.client.ui.util.DisplayTextField;
import megamek.common.equipment.EquipmentType;
import megamek.common.equipment.MiscType;
import megamek.common.equipment.Mounted;
import megamek.common.exceptions.LocationFullException;
import megamek.common.units.Entity;
import megamek.common.units.LandAirMek;
import megamek.common.units.Mek;
import megameklab.ui.EntitySource;
import megameklab.ui.listeners.MekBuildListener;
import megameklab.ui.util.IView;
import megameklab.util.UnitUtil;

/**
 * This view block allows entering additional fuel tanks for LandAirMeks
 *
 * @author Simon (Juliez)
 */
public class BMLAMFuelView extends IView implements ChangeListener {

    private static final EquipmentType FUEL_TANK = MiscType.get(LAM_FUEL_TANK);

    private final List<MekBuildListener> listeners = new CopyOnWriteArrayList<>();

    private final ResourceBundle I18N = ResourceBundle.getBundle("megameklab.resources.Views");
    private final SpinnerNumberModel fuelTonsSpnModel = new SpinnerNumberModel(0, 0, 84, 1);
    private final JSpinner fuelTonsSpn = new JSpinner(fuelTonsSpnModel);
    private final DisplayTextField txtFuelPoints = new DisplayTextField();

    public BMLAMFuelView(EntitySource entitySource) {
        super(entitySource);
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = STANDARD_INSETS;

        gbc.gridx = 0;
        add(createLabel(
              I18N,
              "lblFuelMass",
              "FuelView.lblFuelMass.text",
              "FuelView.lblFuelMass.tooltip"
        ), gbc);
        add(createLabel(
              I18N,
              "lblFuelPoints",
              "FuelView.lblFuelPoints.text",
              "FuelView.lblFuelPoints.tooltip"
        ), gbc);

        gbc.gridx++;
        gbc.weightx = 1;
        add(fuelTonsSpn, gbc);
        add(txtFuelPoints, gbc);

        fuelTonsSpn.setToolTipText(I18N.getString("FuelView.lblFuelMass.tooltip"));
        fuelTonsSpn.addChangeListener(this);
        txtFuelPoints.setToolTipText(I18N.getString("FuelView.lblFuelPoints.tooltip"));
        txtFuelPoints.setHorizontalAlignment(SwingConstants.RIGHT);
    }

    public void setFromEntity(Mek mek) {
        fuelTonsSpnModel.setValue(fuelTanks(mek));
        updateFuelPointsLabel();
    }

    /**
     * Returns the current number of LAM Fuel Tanks on the Mek, including unallocated. Always returns 0 for non-LAM.
     *
     * @param mek The Mek unit
     *
     * @return The Mek's current LAM Fuel Tank count
     */
    private int fuelTanks(Mek mek) {
        return (mek instanceof LandAirMek) ? mek.countWorkingMisc(MiscType.F_LAM_FUEL_TANK) : 0;
    }

    private void updateFuelPointsLabel() {
        txtFuelPoints.setText(String.valueOf(80 * (1 + fuelTanks(getMek()))));
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if (e.getSource() == fuelTonsSpn) {
            int currentTanks = fuelTanks(getMek());
            int newTanks = (int) fuelTonsSpn.getValue();
            if (newTanks > currentTanks) {
                addTanks(newTanks - currentTanks);
            } else {
                deleteTanks(currentTanks - newTanks);
            }
            updateFuelPointsLabel();
            listeners.forEach(l -> l.engineChanged(getMek().getEngine()));
        }
    }

    private void deleteTanks(int number) {
        // Remove unallocated fuel tanks first
        List<Mounted<?>> fuelTanks = getMek().getMisc().stream()
              .filter(mounted -> mounted.getType().hasFlag(MiscType.F_LAM_FUEL_TANK))
              .filter(mounted -> mounted.getLocation() == Entity.LOC_NONE)
              .collect(Collectors.toList());
        for (Mounted<?> fuelTank : fuelTanks) {
            if (number > 0) {
                UnitUtil.removeMounted(getMek(), fuelTank);
                number--;
            } else {
                return;
            }
        }
        // Must remove more, so take allocated fuel tanks
        fuelTanks = getMek().getMisc().stream()
              .filter(mounted -> mounted.getType().hasFlag(MiscType.F_LAM_FUEL_TANK))
              .collect(Collectors.toList());
        for (Mounted<?> fuelTank : fuelTanks) {
            if (number > 0) {
                UnitUtil.removeMounted(getMek(), fuelTank);
                number--;
            } else {
                return;
            }
        }
    }

    private void addTanks(int number) {
        for (int i = 0; i < number; i++) {
            try {
                Mounted<?> mount = Mounted.createMounted(getMek(), FUEL_TANK);
                getMek().addEquipment(mount, Entity.LOC_NONE, false);
            } catch (LocationFullException ignored) {
                // this can't happen, we add to Entity.LOC_NONE
            }
        }
    }

    public void addListener(MekBuildListener l) {
        listeners.add(l);
    }

    public void removeListener(MekBuildListener l) {
        listeners.remove(l);
    }
}
