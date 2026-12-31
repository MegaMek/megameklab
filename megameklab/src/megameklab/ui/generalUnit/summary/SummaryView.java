/*
 * Copyright (C) 2023-2026 The MegaMek Team. All Rights Reserved.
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
package megameklab.ui.generalUnit.summary;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import megamek.common.units.Entity;
import megameklab.ui.EntitySource;
import megameklab.ui.util.IView;

/**
 * This class represents the unit weight / crit / availability summary table on the structure tab. To construct it, it
 * needs an {@link EntitySource} as well as a list of {@link SummaryItem} that can be directly constructed in the
 * constructor call of this view.
 */
public class SummaryView extends IView {
    private final ResourceBundle I18N = ResourceBundle.getBundle("megameklab.resources.Views");
    private final List<SummaryItem> summaryItemList = new ArrayList<>();
    private final JLabel earliestYear = new JLabel("", SwingConstants.CENTER);

    /**
     * Constructs a new summary table having the given summary items in the order they are listed.
     *
     * @param entitySource The EntitySource (cannot be null)
     * @param summaryItems The SummaryItems to show
     */
    public SummaryView(EntitySource entitySource, SummaryItem... summaryItems) {
        super(entitySource);
        initialize(true, Arrays.asList(summaryItems));
    }

    /**
     * Constructs a new summary table having the given summary items in the order they are listed.
     *
     * @param entitySource The EntitySource (cannot be null)
     * @param showCrits    When false, the crits column is hidden
     * @param summaryItems The SummaryItems to show
     */
    @Deprecated(since = "0.51.0", forRemoval = true)
    public SummaryView(EntitySource entitySource, boolean showCrits, SummaryItem... summaryItems) {
        super(entitySource);
        initialize(showCrits, Arrays.asList(summaryItems));
    }

    public void refresh() {
        refresh(getEntity());
    }

    // Internals ######################

    private void initialize(boolean showCrits, List<SummaryItem> getSummaryItems) {
        summaryItemList.clear();
        summaryItemList.addAll(getSummaryItems);

        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder(I18N.getString("SummaryView.title")));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = STANDARD_INSETS;

        gbc.gridx = 0;
        add(new JLabel(), gbc);
        for (SummaryItem summaryItem : summaryItemList) {
            add(new JLabel(summaryItem.getName() + ":", SwingConstants.RIGHT), gbc);
        }

        gbc.gridx++;
        add(new JLabel(I18N.getString("SummaryView.weight"), SwingConstants.CENTER), gbc);
        for (SummaryItem summaryItem : summaryItemList) {
            add(summaryItem.getWeightComponent(), gbc);
        }

        if (showCrits) {
            gbc.gridx++;
            add(new JLabel(I18N.getString("SummaryView.crits"), SwingConstants.CENTER), gbc);
            for (SummaryItem summaryItem : summaryItemList) {
                add(summaryItem.getCritsComponent(), gbc);
            }
        }

        gbc.gridx++;
        add(new JLabel(I18N.getString("SummaryView.availability"), SwingConstants.CENTER), gbc);
        for (SummaryItem summaryItem : summaryItemList) {
            add(summaryItem.getAvailabilityComponent(), gbc);
        }

        gbc.gridx = 0;
        gbc.gridy = summaryItemList.size() + 1;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        add(Box.createVerticalStrut(12), gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        add(earliestYear, gbc);
    }

    private void refresh(Entity entity) {
        summaryItemList.forEach(summaryItem -> summaryItem.refresh(entity));
        entity.recalculateTechAdvancement();
        earliestYear.setText("Earliest Possible Year: " + entity.getEarliestTechDate());
    }
}
