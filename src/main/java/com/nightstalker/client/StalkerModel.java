package com.nightstalker.client;

import com.nightstalker.NightStalkerMod;
import com.nightstalker.StalkerEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class StalkerModel extends SinglePartEntityModel<StalkerEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of(NightStalkerMod.ID, "stalker"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart chest;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;
    private final ModelPart rightFoot;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart leftLeg;
    private final ModelPart leftShin;
    private final ModelPart leftFoot;

    public StalkerModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.chest = body.getChild("chest");
        this.neck = chest.getChild("neck");
        this.head = neck.getChild("head");
        this.rightArm = chest.getChild("right_arm");
        this.rightForearm = rightArm.getChild("right_forearm");
        this.rightLeg = root.getChild("right_leg");
        this.rightShin = rightLeg.getChild("right_shin");
        this.rightFoot = rightShin.getChild("right_foot");
        this.leftArm = chest.getChild("left_arm");
        this.leftForearm = leftArm.getChild("left_forearm");
        this.leftLeg = root.getChild("left_leg");
        this.leftShin = leftLeg.getChild("left_shin");
        this.leftFoot = leftShin.getChild("left_foot");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData bodyData = root.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-3f, -2f, -1.5f, 6, 3, 3)
                .uv(18, 0).cuboid(-2f, 1f, -1f, 4, 1, 2)
                .uv(30, 0).cuboid(-1f, -6f, -0.5f, 2, 4, 2, new Dilation(0.2f))
                .uv(38, 0).cuboid(-1f, 0f, -1f, 2, 1, 2),
                ModelTransform.pivot(0f, -9f, 0f));
        ModelPartData chestData = bodyData.addChild("chest", ModelPartBuilder.create()
                .uv(46, 0).cuboid(-4f, -9f, -2f, 8, 6, 4)
                .uv(70, 0).cuboid(-3f, -3f, -1.5f, 6, 3, 3),
                ModelTransform.pivot(0f, -6f, 0f));
        ModelPartData neckData = chestData.addChild("neck", ModelPartBuilder.create()
                .uv(88, 0).cuboid(-1f, -2f, -1f, 2, 3, 2),
                ModelTransform.pivot(0f, -9f, -0.5f));
        ModelPartData headData = neckData.addChild("head", ModelPartBuilder.create()
                .uv(96, 0).cuboid(-3.5f, -8.5f, -4f, 7, 6, 7)
                .uv(0, 13).cuboid(-2.5f, -2.5f, -4f, 5, 3, 4),
                ModelTransform.pivot(0f, -1f, -1f));
        ModelPartData rightArmData = chestData.addChild("right_arm", ModelPartBuilder.create()
                .uv(18, 13).cuboid(-1f, -0.5f, -1f, 2, 13, 2),
                ModelTransform.pivot(-5f, -8f, 0f));
        ModelPartData rightForearmData = rightArmData.addChild("right_forearm", ModelPartBuilder.create()
                .uv(26, 13).cuboid(-1f, 0f, -1f, 2, 10, 2, new Dilation(-0.1f))
                .uv(34, 13).cuboid(-1f, -0.5f, -1f, 2, 2, 2, new Dilation(0.15f)),
                ModelTransform.pivot(0f, 12.5f, 0f));
        ModelPartData rightHandData = rightForearmData.addChild("right_hand", ModelPartBuilder.create()
                .uv(42, 13).cuboid(-1f, 0f, -1f, 2, 3, 2, new Dilation(-0.05f)),
                ModelTransform.pivot(0f, 10f, 0f));
        ModelPartData rightFinger0Data = rightHandData.addChild("right_finger0", ModelPartBuilder.create()
                .uv(50, 13).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.05f)),
                ModelTransform.of(-0.3f, 3f, -0.9f, -0.12f, 0f, -0.08f));
        ModelPartData rightTip0Data = rightFinger0Data.addChild("right_tip0", ModelPartBuilder.create()
                .uv(54, 13).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.12f)),
                ModelTransform.of(0f, 3f, 0f, -0.3f, 0f, 0.3f));
        ModelPartData rightFinger1Data = rightHandData.addChild("right_finger1", ModelPartBuilder.create()
                .uv(58, 13).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.05f)),
                ModelTransform.of(-0.3f, 3f, 0.7f, -0.12f, 0f, -0.08f));
        ModelPartData rightTip1Data = rightFinger1Data.addChild("right_tip1", ModelPartBuilder.create()
                .uv(62, 13).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.12f)),
                ModelTransform.of(0f, 3f, 0f, -0.3f, 0f, 0.3f));
        ModelPartData rightThumbData = rightHandData.addChild("right_thumb", ModelPartBuilder.create()
                .uv(66, 13).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.1f)),
                ModelTransform.of(1f, 1f, -0.5f, -0.25f, 0f, -0.3f));
        ModelPartData rightLegData = root.addChild("right_leg", ModelPartBuilder.create()
                .uv(70, 13).cuboid(-1f, 0f, -1f, 2, 13, 2)
                .uv(78, 13).cuboid(-1f, 0f, -1f, 2, 6, 2, new Dilation(0.15f)),
                ModelTransform.of(-2f, -9f, 0f, 0f, 0f, 0.06f));
        ModelPartData rightShinData = rightLegData.addChild("right_shin", ModelPartBuilder.create()
                .uv(86, 13).cuboid(-1f, 0f, -1f, 2, 18, 2, new Dilation(-0.1f))
                .uv(94, 13).cuboid(-1f, -1f, -1f, 2, 2, 2, new Dilation(0.2f)),
                ModelTransform.pivot(0f, 13f, 0f));
        ModelPartData rightFootData = rightShinData.addChild("right_foot", ModelPartBuilder.create()
                .uv(102, 13).cuboid(-1.5f, 0f, -3f, 3, 2, 4)
                .uv(116, 13).cuboid(-1.6f, 1f, -5f, 1, 1, 2, new Dilation(-0.04f))
                .uv(122, 13).cuboid(-0.5f, 1f, -5f, 1, 1, 2, new Dilation(-0.04f))
                .uv(0, 33).cuboid(0.6f, 1f, -5f, 1, 1, 2, new Dilation(-0.04f)),
                ModelTransform.pivot(0f, 18f, 0f));
        ModelPartData leftArmData = chestData.addChild("left_arm", ModelPartBuilder.create()
                .uv(6, 33).cuboid(-1f, -0.5f, -1f, 2, 13, 2),
                ModelTransform.pivot(5f, -8f, 0f));
        ModelPartData leftForearmData = leftArmData.addChild("left_forearm", ModelPartBuilder.create()
                .uv(14, 33).cuboid(-1f, 0f, -1f, 2, 10, 2, new Dilation(-0.1f))
                .uv(22, 33).cuboid(-1f, -0.5f, -1f, 2, 2, 2, new Dilation(0.15f)),
                ModelTransform.pivot(0f, 12.5f, 0f));
        ModelPartData leftHandData = leftForearmData.addChild("left_hand", ModelPartBuilder.create()
                .uv(30, 33).cuboid(-1f, 0f, -1f, 2, 3, 2, new Dilation(-0.05f)),
                ModelTransform.pivot(0f, 10f, 0f));
        ModelPartData leftFinger0Data = leftHandData.addChild("left_finger0", ModelPartBuilder.create()
                .uv(38, 33).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.05f)),
                ModelTransform.of(0.3f, 3f, -0.9f, -0.12f, 0f, 0.08f));
        ModelPartData leftTip0Data = leftFinger0Data.addChild("left_tip0", ModelPartBuilder.create()
                .uv(42, 33).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.12f)),
                ModelTransform.of(0f, 3f, 0f, -0.3f, 0f, -0.3f));
        ModelPartData leftFinger1Data = leftHandData.addChild("left_finger1", ModelPartBuilder.create()
                .uv(46, 33).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.05f)),
                ModelTransform.of(0.3f, 3f, 0.7f, -0.12f, 0f, 0.08f));
        ModelPartData leftTip1Data = leftFinger1Data.addChild("left_tip1", ModelPartBuilder.create()
                .uv(50, 33).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.12f)),
                ModelTransform.of(0f, 3f, 0f, -0.3f, 0f, -0.3f));
        ModelPartData leftThumbData = leftHandData.addChild("left_thumb", ModelPartBuilder.create()
                .uv(54, 33).cuboid(-0.5f, 0f, -0.5f, 1, 3, 1, new Dilation(-0.1f)),
                ModelTransform.of(-1f, 1f, -0.5f, -0.25f, 0f, 0.3f));
        ModelPartData leftLegData = root.addChild("left_leg", ModelPartBuilder.create()
                .uv(58, 33).cuboid(-1f, 0f, -1f, 2, 13, 2)
                .uv(66, 33).cuboid(-1f, 0f, -1f, 2, 6, 2, new Dilation(0.15f)),
                ModelTransform.of(2f, -9f, 0f, 0f, 0f, -0.06f));
        ModelPartData leftShinData = leftLegData.addChild("left_shin", ModelPartBuilder.create()
                .uv(74, 33).cuboid(-1f, 0f, -1f, 2, 18, 2, new Dilation(-0.1f))
                .uv(82, 33).cuboid(-1f, -1f, -1f, 2, 2, 2, new Dilation(0.2f)),
                ModelTransform.pivot(0f, 13f, 0f));
        ModelPartData leftFootData = leftShinData.addChild("left_foot", ModelPartBuilder.create()
                .uv(90, 33).cuboid(-1.5f, 0f, -3f, 3, 2, 4)
                .uv(104, 33).cuboid(-1.6f, 1f, -5f, 1, 1, 2, new Dilation(-0.04f))
                .uv(110, 33).cuboid(-0.5f, 1f, -5f, 1, 1, 2, new Dilation(-0.04f))
                .uv(116, 33).cuboid(0.6f, 1f, -5f, 1, 1, 2, new Dilation(-0.04f)),
                ModelTransform.pivot(0f, 18f, 0f));
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public ModelPart getPart() { return root; }

    @Override
    public void setAngles(StalkerEntity e, float limbAngle, float limbDistance,
                          float time, float headYaw, float headPitch) {
        root.traverse().forEach(ModelPart::resetTransform);

        float delta = MathHelper.clamp(time - e.age, 0, 1);
        float chase = MathHelper.lerp(delta, e.prevChase, e.chase);
        float stare = MathHelper.lerp(delta, e.prevStare, e.stare);
        float smash = MathHelper.lerp(delta, e.prevSmash, e.smash);

        float scream = MathHelper.lerp(delta, e.prevScream, e.scream);

        float walk = Math.min(limbDistance, 1.0f);
        float phase = limbAngle * 0.55f;
        float sin = MathHelper.sin(phase);
        float cos = MathHelper.cos(phase);
        float breath = MathHelper.sin(time * 0.07f);

        // Корпус: дыхание, сутулость, рывок вперёд при погоне
        float lean = 0.08f + 0.5f * chase + 0.2f * smash + 0.35f * scream;
        body.pitch = lean * 0.6f;
        body.roll = sin * walk * 0.08f;
        chest.pitch = lean * 0.4f + breath * 0.03f;
        chest.yaw = sin * walk * 0.15f;

        // Голова: сильный наклон набок, особенно когда смотрит
        neck.pitch = -lean * 0.5f;
        head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE - lean * 0.5f;
        head.roll = 0.08f + 0.55f * stare + breath * 0.04f;

        // Редкие судорожные подёргивания (плавный всплеск)
        float t = (time + e.getId() * 13) % 55;
        if (t < 8) {
            float jerk = MathHelper.sin(t / 8f * MathHelper.PI);
            head.roll += MathHelper.sin(t * 2.2f) * jerk * 0.3f;
            chest.roll += jerk * 0.08f;
        }

        // Крик: голова вытягивается и бешено трясётся
        head.yScale = 1 + 0.4f * scream;
        head.yaw += MathHelper.sin(time * 3.1f) * 0.25f * scream;
        head.roll += MathHelper.sin(time * 2.3f) * 0.4f * scream;
        chest.roll += MathHelper.sin(time * 2.7f) * 0.05f * scream;

        // Ноги: длинный крадущийся шаг с заметным сгибом колен
        rightLeg.pitch = sin * walk * (0.7f + 0.3f * chase);
        leftLeg.pitch = -sin * walk * (0.7f + 0.3f * chase);
        rightShin.pitch = Math.max(0, -cos) * walk * 1.2f + 0.05f;
        leftShin.pitch = Math.max(0, cos) * walk * 1.2f + 0.05f;
        rightFoot.pitch = -rightShin.pitch * 0.4f;
        leftFoot.pitch = -leftShin.pitch * 0.4f;

        arm(rightArm, rightForearm, 1, -sin, walk, chase, time);
        arm(leftArm, leftForearm, -1, sin, walk, chase, time);

        // Крик: руки раскинуты, будто сейчас схватит
        rightArm.pitch = MathHelper.lerp(scream, rightArm.pitch, -1.1f);
        leftArm.pitch = MathHelper.lerp(scream, leftArm.pitch, -1.1f);
        rightArm.roll = MathHelper.lerp(scream, rightArm.roll, 1.0f);
        leftArm.roll = MathHelper.lerp(scream, leftArm.roll, -1.0f);
        rightForearm.pitch -= 0.8f * scream;
        leftForearm.pitch -= 0.8f * scream;

        float crouch = MathHelper.lerp(delta, e.prevCrouch, e.crouch);
        float crawl = MathHelper.lerp(delta, e.prevCrawl, e.crawl);
        float climb = MathHelper.lerp(delta, e.prevClimb, e.climb);

        // Пригнулся: колени согнуты, таз опущен
        root.pivotY += 14 * crouch;
        chest.pitch += 0.35f * crouch;
        body.pitch += 0.3f * crouch;
        head.pitch -= 0.3f * crouch;
        rightLeg.pitch -= 1.2f * crouch;
        leftLeg.pitch -= 1.2f * crouch;
        rightShin.pitch += 2.0f * crouch;
        leftShin.pitch += 2.0f * crouch;

        // Ползёт: тело почти лежит, руки загребают вперёд
        float paw = MathHelper.sin(phase) * 0.35f * walk;
        root.pivotY += 27 * crawl;
        body.pitch = MathHelper.lerp(crawl, body.pitch, 1.1f);
        chest.pitch = MathHelper.lerp(crawl, chest.pitch, 0.4f);
        head.pitch = MathHelper.lerp(crawl, head.pitch, -1.3f);
        rightLeg.pitch = MathHelper.lerp(crawl, rightLeg.pitch, 1.45f + paw * 0.3f);
        leftLeg.pitch = MathHelper.lerp(crawl, leftLeg.pitch, 1.45f - paw * 0.3f);
        rightShin.pitch = MathHelper.lerp(crawl, rightShin.pitch, 0.1f);
        leftShin.pitch = MathHelper.lerp(crawl, leftShin.pitch, 0.1f);
        rightArm.pitch = MathHelper.lerp(crawl, rightArm.pitch, -2.7f + paw);
        leftArm.pitch = MathHelper.lerp(crawl, leftArm.pitch, -2.7f - paw);

        // Лезет по стене: руки по очереди тянутся вверх
        float grab = MathHelper.sin(time * 0.8f);
        rightArm.pitch = MathHelper.lerp(climb, rightArm.pitch, -2.6f + grab * 0.5f);
        leftArm.pitch = MathHelper.lerp(climb, leftArm.pitch, -2.6f - grab * 0.5f);
        rightLeg.pitch = MathHelper.lerp(climb, rightLeg.pitch, -0.6f - grab * 0.5f);
        leftLeg.pitch = MathHelper.lerp(climb, leftLeg.pitch, -0.6f + grab * 0.5f);

        // Поза из чертежа: колени чуть вперёд, голова наклонена
        float stand = 1 - crawl;
        root.pivotY += 0.5f * stand;
        head.pitch += 0.25f * stand;
        rightLeg.pitch -= 0.18f * stand;
        leftLeg.pitch -= 0.18f * stand;
        rightShin.pitch += 0.32f * stand;
        leftShin.pitch += 0.32f * stand;
        rightFoot.pitch -= 0.14f * stand;
        leftFoot.pitch -= 0.14f * stand;

        // Прислушивается: медленно водит головой, склонив её набок
        float listen = MathHelper.lerp(delta, e.prevListen, e.listen);
        head.yaw += MathHelper.sin(time * 0.08f) * 0.9f * listen;
        head.roll += 0.45f * listen;
        chest.pitch += 0.15f * listen;

        // Замах и удар
        if (handSwingProgress > 0 || smash > 0.01f) {
            float hit = MathHelper.sin(handSwingProgress * MathHelper.PI);
            float ready = -1.2f * smash;
            rightArm.pitch += ready - hit * 1.8f;
            leftArm.pitch += ready - hit * 1.0f;
            rightForearm.pitch -= hit * 0.6f;
            chest.yaw -= hit * 0.3f;
        }
    }

    private void arm(ModelPart upper, ModelPart fore, int side, float swing,
                     float walk, float chase, float time) {
        float sway = MathHelper.sin(time * 0.05f + side) * 0.05f;
        // При погоне руки тянутся вперёд и скребут воздух
        float reach = -1.35f + MathHelper.sin(time * 0.5f + side * 1.5f) * 0.2f;
        upper.pitch = MathHelper.lerp(chase, swing * walk * 0.5f + sway, reach);
        upper.roll = side * (0.09f + 0.12f * chase);
        fore.pitch = -0.15f - 0.35f * chase + sway;
    }
}
