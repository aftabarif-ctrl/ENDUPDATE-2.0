package dev.voidguillotine.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** A static model for effect entities; all motion is applied to the pose stack. */
public class FxModel extends EntityModel<FxRenderState> {
	public FxModel(ModelPart root) {
		super(root);
	}
}
