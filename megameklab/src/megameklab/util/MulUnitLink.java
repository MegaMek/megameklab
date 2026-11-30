/*
 * Copyright (C) 2026 The MegaMek Team. All Rights Reserved.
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
package megameklab.util;

import java.util.Locale;

import jakarta.annotation.Nullable;

/**
 * Builds the link to a unit's page on the Master Unit List.
 *
 * <p>The Master Unit List moved to a new site that finds units by name, not by MUL ID. A unit's page is the site
 * address followed by its name in lower case, with every run of other characters turned into a single hyphen. For
 * example, {@code Elemental Battle Armor [Laser](Sqd5)} is found at {@code .../units/elemental-battle-armor-laser-sqd5}.
 * The site ignores case.</p>
 */
public final class MulUnitLink {
    /** The address of the unit pages on the Master Unit List; the unit's name slug follows it. */
    public static final String MUL_UNIT_URL_PREFIX = "https://masterunitlist.battletech.com/units/";

    private MulUnitLink() {}

    /**
     * Returns the Master Unit List page for a unit, built from its name the way MegaMek writes it:
     * {@code Chassis (Clan name) Model}.
     *
     * @param chassis  the unit's chassis, e.g. {@code Mad Cat}
     * @param clanName the unit's second chassis name, e.g. {@code Timber Wolf}, or {@code null} or blank if it has
     *                 none
     * @param model    the unit's model, e.g. {@code Prime}, or {@code null} or blank if it has none
     *
     * @return the full address of the unit's page
     */
    public static String unitUrl(String chassis, @Nullable String clanName, @Nullable String model) {
        StringBuilder name = new StringBuilder(chassis);
        if ((clanName != null) && !clanName.isBlank()) {
            name.append(" (").append(clanName).append(')');
        }
        if ((model != null) && !model.isBlank()) {
            name.append(' ').append(model);
        }
        return MUL_UNIT_URL_PREFIX + slug(name.toString());
    }

    /**
     * Turns a unit name into the form the Master Unit List uses in its addresses: lower case, apostrophes removed, and
     * every run of characters that are not letters or digits replaced by one hyphen, with none at either end.
     *
     * @param name the unit's full name
     *
     * @return the name as it appears in the unit's address
     */
    static String slug(String name) {
        String lowerCase = name.toLowerCase(Locale.ROOT).replace("'", "");
        String hyphenated = lowerCase.replaceAll("[^a-z0-9]+", "-");
        return hyphenated.replaceAll("^-+|-+$", "");
    }
}
