/*
 * Copyright (C) 2024-2026 The MegaMek Team. All Rights Reserved.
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

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.ResourceBundle;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;

import megamek.client.ui.dialogs.UnitLoadingDialog;
import megamek.client.ui.dialogs.iconChooser.EntityImagePanel;
import megamek.client.ui.tileset.MMStaticDirectoryManager;
import megamek.client.ui.util.FluffImageHelper;
import megamek.client.ui.util.PlayerColour;
import megamek.common.icons.Camouflage;
import megamek.common.units.Entity;
import megamek.common.util.ImageUtil;
import megamek.logging.MMLogger;
import megameklab.ui.PopupMessages;
import megameklab.ui.dialog.MMLFileChooser;
import megameklab.ui.dialog.MegaMekLabUnitSelectorDialog;
import megameklab.ui.util.PreviewCamouflage;
import megameklab.ui.util.RefreshListener;

/**
 * This view displays the icon that the unit will use in MM and MHQ and allows selecting a different icon from file or
 * from another unit from the cache. If an icon is selected, it will be stored as part of the unit file in base64
 * encoding when saved. Note that this is for custom units, as canon units will use the mekset to identify and load
 * icons and will not store them in the unit file.
 */
public class IconView extends BuildView {
    private final ResourceBundle I18N = ResourceBundle.getBundle("megameklab.resources.Views");
    private static final MMLogger logger = MMLogger.create(IconView.class);

    private static final Camouflage CAMO_MEKSET = PreviewCamouflage.of(PlayerColour.GRAY);
    private static final Camouflage CAMO_EMBEDDED = PreviewCamouflage.of(PlayerColour.GOLD);

    private final EntityImagePanel entityImage = new EntityImagePanel(null, null);
    private final JButton btnFileIcon = new JButton(I18N.getString("IconView.btnFileIcon.text"));
    private final JButton btnCacheIcon = new JButton(I18N.getString("IconView.btnCacheIcon.text"));
    private final JButton btnRemoveIcon = new JButton(I18N.getString("IconView.btnRemoveIcon.text"));

    private Entity entity;
    private RefreshListener refreshListener;

    public IconView() {
        initUI();
    }

    /**
     * Registers a listener notified whenever the unit's icon changes, so dependent views (e.g. the preview and a linked
     * Battlefield Support Asset card) can re-render. Optional; when unset, an icon change only updates this view.
     *
     * @param refreshListener the listener to notify, or {@code null} to clear it
     */
    public void setRefreshedListener(RefreshListener refreshListener) {
        this.refreshListener = refreshListener;
    }

    private void notifyIconChanged() {
        if (refreshListener != null) {
            refreshListener.refreshPreview();
        }
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder(I18N.getString("IconView.title")));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = STANDARD_INSETS;

        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.gridheight = GridBagConstraints.REMAINDER;
        JPanel iconPanel = new JPanel(new GridBagLayout());
        iconPanel.add(entityImage);
        add(iconPanel, gbc);

        gbc.gridx++;
        gbc.gridheight = 1;
        btnFileIcon.setToolTipText(I18N.getString("IconView.btnFileIcon.tooltip"));
        add(btnFileIcon, gbc);
        btnFileIcon.addActionListener(e -> chooseIconFromFile());
        btnCacheIcon.setToolTipText(I18N.getString("IconView.btnCacheIcon.tooltip"));
        add(btnCacheIcon, gbc);
        btnCacheIcon.addActionListener(e -> chooseIconFromUnitCache());
        btnRemoveIcon.setToolTipText(I18N.getString("IconView.btnRemoveIcon.tooltip"));
        add(btnRemoveIcon, gbc);
        btnRemoveIcon.addActionListener(e -> removeIcon());
    }

    public void setFromEntity(Entity en) {
        entity = en;
        refresh();
    }

    public void refresh() {
        if (entity != null) {
            entityImage.updateDisplayedEntity(entity, entity.hasEmbeddedIcon() ? CAMO_EMBEDDED : CAMO_MEKSET);
            if (entity.hasEmbeddedIcon()) {
                entityImage.setToolTipText(I18N.getString("IconView.customIcon.tooltip"));
            } else {
                entityImage
                      .setToolTipText(I18N.getString("IconView.defaultIcon.tooltip"));
            }
        }
        btnFileIcon.setEnabled(entity != null);
        btnCacheIcon.setEnabled(entity != null);
        btnRemoveIcon.setEnabled((entity != null) && entity.hasEmbeddedIcon());
    }

    private void chooseIconFromFile() {
        var imageChooser = new MMLFileChooser();
        int result = imageChooser.showOpenDialog(this);
        if ((result == JFileChooser.APPROVE_OPTION) && (imageChooser.getSelectedFile() != null)) {
            File imageFile = imageChooser.getSelectedFile();
            if (imageFile.isFile()) {
                String lowerCaseName = imageFile.toString();
                if (Arrays.stream(FluffImageHelper.EXTENSIONS_FLUFF_IMAGE_FORMATS).noneMatch(lowerCaseName::endsWith)) {
                    PopupMessages.showImproperFileType(this);
                    return;
                }
                try {
                    BufferedImage image = ImageIO.read(imageFile);
                    if (image == null) {
                        PopupMessages.showFileReadError(this, imageFile.toString());
                        return;
                    }
                    if ((image.getWidth() != 84) || (image.getHeight() != 72)) {
                        PopupMessages.showWrongIconSize(this);
                        return;
                    }
                    entity.setIcon(ImageUtil.base64TextEncodeImage(image));
                } catch (Exception ex) {
                    PopupMessages.showFileReadError(this, imageFile.toString(), ex.getMessage());
                    logger.error("", ex);
                }
            }
        }
        refresh();
        notifyIconChanged();
    }

    private void chooseIconFromUnitCache() {
        UnitLoadingDialog unitLoadingDialog = new UnitLoadingDialog(null);
        unitLoadingDialog.setVisible(true);
        MegaMekLabUnitSelectorDialog viewer = new MegaMekLabUnitSelectorDialog(null, unitLoadingDialog, false);
        try {
            Entity chosenEntity = viewer.getChosenEntity();
            if (chosenEntity != null) {
                final Image image = MMStaticDirectoryManager.getMekTileset().imageFor(chosenEntity);
                entity.setIcon(ImageUtil.base64TextEncodeImage(image));
            }
        } finally {
            unitLoadingDialog.dispose();
            viewer.dispose();
            refresh();
            notifyIconChanged();
        }
    }

    private void removeIcon() {
        entity.setIcon("");
        refresh();
        notifyIconChanged();
    }
}
