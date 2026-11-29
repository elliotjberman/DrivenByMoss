// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2017-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.framework.view;

import de.mossgrabers.controller.ableton.push.mode.device.DeviceLayerDetailsMode;
import de.mossgrabers.framework.configuration.Configuration;
import de.mossgrabers.framework.controller.ButtonID;
import de.mossgrabers.framework.controller.IControlSurface;
import de.mossgrabers.framework.controller.color.ColorEx;
import de.mossgrabers.framework.controller.grid.IPadGrid;
import de.mossgrabers.framework.daw.DAWColor;
import de.mossgrabers.framework.daw.IModel;
import de.mossgrabers.framework.daw.clip.IClip;
import de.mossgrabers.framework.daw.data.ILayer;
import de.mossgrabers.framework.daw.data.bank.IBank;
import de.mossgrabers.framework.featuregroup.AbstractFeatureGroup;
import de.mossgrabers.framework.featuregroup.AbstractView;
import de.mossgrabers.framework.featuregroup.IMode;
import de.mossgrabers.framework.mode.Modes;

import java.util.Optional;


/**
 * Presents the DAW colors for the selected layer or clip.
 *
 * @param <S> The type of the control surface
 * @param <C> The type of the configuration
 *
 * @author Jürgen Moßgraber
 */
public class ColorView<S extends IControlSurface<C>, C extends Configuration> extends AbstractView<S, C>
{
    private final int       pageSize;
    private ColorSelectMode mode;


    /**
     * Constructor.
     *
     * @param surface The surface
     * @param model The model
     */
    public ColorView (final S surface, final IModel model)
    {
        super ("Color", surface, model);

        this.mode = ColorSelectMode.MODE_LAYER;

        final IPadGrid padGrid = this.surface.getPadGrid ();
        this.pageSize = padGrid.getCols () * padGrid.getRows ();
    }


    /**
     * Set the color selections mode.
     *
     * @param mode The selection mode
     */
    public void setMode (final ColorSelectMode mode)
    {
        this.mode = mode;
    }


    // TODO(UI migration): Move Color drawing and selection together after the Note/Drum route
    // handoff supports native-note suppression and exact return; keep this behavior unchanged.
    /** {@inheritDoc} */
    @Override
    public void drawGrid ()
    {
        final IPadGrid padGrid = this.surface.getPadGrid ();
        final DAWColor [] dawColors = DAWColor.values ();
        for (int i = 0; i < this.pageSize; i++)
        {
            padGrid.light (36 + i, i < dawColors.length ? dawColors[i].name () : IPadGrid.GRID_OFF);
        }
    }


    /** {@inheritDoc} */
    @Override
    public void onGridNote (final int note, final int velocity)
    {
        if (velocity > 0)
            return;

        final int color = note - 36;

        final DAWColor [] dawColors = DAWColor.values ();
        if (color < dawColors.length)
        {
            final ColorEx entry = dawColors[color].getColor ();
            switch (this.mode)
            {
                case MODE_LAYER:
                    final IBank<? extends ILayer> layerBank = this.getLayerBank ();
                    final Optional<?> selectedItem = layerBank.getSelectedItem ();
                    if (selectedItem.isPresent ())
                        ((ILayer) selectedItem.get ()).setColor (entry);
                    break;

                case MODE_CLIP:
                    final IClip clip = this.model.getCursorClip ();
                    if (clip.doesExist ())
                        clip.setColor (entry);
                    break;
            }
        }
        this.surface.getViewManager ().restore ();
    }


    /** {@inheritDoc} */
    @Override
    public String getButtonColorID (final ButtonID buttonID)
    {
        return AbstractFeatureGroup.BUTTON_COLOR_OFF;
    }


    private IBank<? extends ILayer> getLayerBank ()
    {
        final IMode mode = this.surface.getModeManager ().get (Modes.DEVICE_LAYER_DETAILS);
        return ((DeviceLayerDetailsMode) mode).getBank ();
    }
}