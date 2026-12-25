const container = document.getElementById("skin-container");

const getWidth = () => container.clientWidth || window.innerWidth || 300;
const getHeight = () => container.clientHeight || window.innerHeight || 400;

const skinViewer = new skinview3d.SkinViewer({
    canvas: document.createElement("canvas"),
    width: getWidth(),
    height: getHeight()
});

container.appendChild(skinViewer.canvas);

//参考 Modrinth 启动器默认的 idle 动画
//https://github.com/modrinth/code/blob/e71a8c10fac3eda05ff9bc34381178f3d11c41de/packages/assets/models/slim-player.gltf#L1653-L1755
class IdleAnimation extends skinview3d.PlayerAnimation {
    constructor() {
        super();
        this.elapsed = 0;
        this.maxDelta = 0.05;
    }

    getCapeRotation(t) {
        const wave1 = Math.sin(t * Math.PI * 2 * 0.3);
        const wave2 = Math.sin(t * Math.PI * 2 * 0.25) * 0.3;

        let normalized = (wave1 + wave2 + 1.3) / 2.6;
        normalized = Math.max(0, Math.min(1, normalized));

        const angleX = 0.15 + normalized * 0.15;

        const waveZ = Math.sin(t * Math.PI * 2 * 0.35);
        const angleZ = 0.03 + (waveZ + 1) / 2 * 0.03;

        return { x: angleX, z: angleZ };
    }

    animate(player, delta) {
        const dt = Math.min(delta, this.maxDelta);
        this.elapsed += dt;

        const t = this.elapsed;

        const breathe = Math.sin(t * 1.2) * 0.04;

        player.skin.body.position.y = Math.sin(t * 2.2) * -0.1 - 6.1;
        player.skin.head.position.y = Math.sin(t * 2.2) * -0.1 - 0.1;

        player.skin.body.rotation.x = Math.sin(t * 2.2) * 0.02;
        player.skin.body.rotation.z = Math.sin(t * 1.5) * 0.01;

        player.skin.head.rotation.y = Math.sin(t * 0.6) * 0.1;
        player.skin.head.rotation.x = Math.sin(t * 2.2) * 0.04;
        player.skin.head.rotation.z = Math.sin(t * 1.5) * 0.01;

        const armX = Math.sin(t * 2.2) * 0.05;
        const armZ = (Math.sin(t * 1.8) + 1) / 2 * -0.05;

        player.skin.rightArm.rotation.x = armX;
        player.skin.leftArm.rotation.x = armX;

        player.skin.rightArm.rotation.z = armZ;
        player.skin.leftArm.rotation.z = -armZ;

        if (player.cape) {
            const capeRot = this.getCapeRotation(t);
            player.cape.rotation.x = capeRot.x;
            player.cape.rotation.z = capeRot.z;
        }
    }

    reset() {
        this.elapsed = 0;
    }
}

// ============================================================
// 人物模型音效（自制合成，无音频素材）
// 灵感来自 FCL 皮肤模型的点击音效；这里全部用 WebAudio 现场
// 合成（振荡器 + 噪声），不搬任何音频文件，无版权素材。
// 浏览器自动播放策略：AudioContext 只能在用户手势后出声，
// 所以动画配套音效在首次点按模型之后才开始响，属正常现象。
// ============================================================
let modelSoundEnabled = true;
let audioCtx = null;

function setModelSound(enabled) {
    modelSoundEnabled = !!enabled;
}

function ensureAudio() {
    if (!modelSoundEnabled) return null;
    try {
        if (!audioCtx) {
            const AC = window.AudioContext || window.webkitAudioContext;
            if (!AC) return null;
            audioCtx = new AC();
        }
        if (audioCtx.state === 'suspended') {
            audioCtx.resume();
        }
        return audioCtx.state === 'running' ? audioCtx : null;
    } catch (e) {
        return null;
    }
}

//手势解锁音频（点按/拖动模型都算）
container.addEventListener('pointerdown', () => { ensureAudio(); });

function synthTone(freqStart, freqEnd, duration, type, volume, delay = 0) {
    const ctx = ensureAudio();
    if (!ctx) return;
    const t0 = ctx.currentTime + delay;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freqStart, t0);
    osc.frequency.exponentialRampToValueAtTime(Math.max(freqEnd, 1), t0 + duration);
    gain.gain.setValueAtTime(volume, t0);
    gain.gain.exponentialRampToValueAtTime(0.0001, t0 + duration);
    osc.connect(gain).connect(ctx.destination);
    osc.start(t0);
    osc.stop(t0 + duration + 0.02);
}

function synthNoise(duration, filterFreqStart, filterFreqEnd, volume, delay = 0) {
    const ctx = ensureAudio();
    if (!ctx) return;
    const t0 = ctx.currentTime + delay;
    const length = Math.max(1, Math.floor(ctx.sampleRate * duration));
    const buffer = ctx.createBuffer(1, length, ctx.sampleRate);
    const data = buffer.getChannelData(0);
    for (let i = 0; i < length; i++) {
        data[i] = (Math.random() * 2 - 1) * (1 - i / length);
    }
    const source = ctx.createBufferSource();
    source.buffer = buffer;
    const filter = ctx.createBiquadFilter();
    filter.type = 'bandpass';
    filter.frequency.setValueAtTime(filterFreqStart, t0);
    filter.frequency.exponentialRampToValueAtTime(Math.max(filterFreqEnd, 10), t0 + duration);
    const gain = ctx.createGain();
    gain.gain.setValueAtTime(volume, t0);
    gain.gain.exponentialRampToValueAtTime(0.0001, t0 + duration);
    source.connect(filter).connect(gain).connect(ctx.destination);
    source.start(t0);
}

//音效清单：点击 / 压扁 / 受击 / 挥手 / 弹跳（邦友的酒）/
//水花（游泳）/ 旋转呼啸 / 跳跃 / 落地 / 坐下
function playModelSound(name) {
    if (!modelSoundEnabled) return;
    switch (name) {
        case 'click':
            synthTone(880, 660, 0.07, 'triangle', 0.08);
            break;
        case 'squash':
            synthTone(320, 90, 0.16, 'sine', 0.14);
            synthTone(120, 260, 0.18, 'sine', 0.10, 0.14);
            break;
        case 'hit':
            synthNoise(0.12, 900, 300, 0.16);
            synthTone(160, 60, 0.15, 'sine', 0.16);
            break;
        case 'wave':
            synthNoise(0.28, 600, 1400, 0.05);
            break;
        case 'bounce':
            synthTone(240, 520, 0.14, 'sine', 0.10);
            break;
        case 'splash':
            synthNoise(0.22, 1800, 700, 0.07);
            break;
        case 'whoosh':
            synthNoise(0.4, 400, 1600, 0.06);
            break;
        case 'jump':
            synthTone(300, 720, 0.18, 'triangle', 0.08);
            break;
        case 'land':
            synthTone(140, 70, 0.12, 'sine', 0.12);
            synthNoise(0.08, 500, 200, 0.06);
            break;
        case 'sit':
            synthTone(200, 110, 0.16, 'sine', 0.09);
            break;
    }
}

// ============================================================
// 人物模型动画预设（动画集与参数参考 Fold Craft Launcher
// （FCL，GPL-3.0），借鉴重写）
// FCL 的动画集：待机/行走/奔跑/潜行/旋转跳/举手奔跑/举手跳跃/
// 游泳/飞行/受击/挥手 +「邦友的酒」（其 spin_jump：坐姿抖动 +
// 匀速自转 + 果冻压扁是同一个动画）+ 坐姿 + 待机随机变体。
// 以下全部按 skinview3d 的关节模型重新写，未复制 FCL 代码；
// 「邦友的酒」与点击弹跳只采用其公开行为参数（见各处注释）。
// ============================================================

function resetModelPose(player) {
    if (player.resetJoints) player.resetJoints();
    player.position.set(0, 0, 0);
    player.rotation.set(0, 0, 0);
    player.scale.set(1, 1, 1);
}

//周期触发器：phase 每跨过一个整数周期触发一次音效
class CycleSound {
    constructor(sound) {
        this.sound = sound;
        this.lastCycle = -1;
    }
    tick(phase) {
        const cycle = Math.floor(phase);
        if (cycle !== this.lastCycle) {
            if (this.lastCycle >= 0) playModelSound(this.sound);
            this.lastCycle = cycle;
        }
    }
}

//游泳：身体放平、自由泳划臂、双腿打水、头抬起
class SwimmingAnimation extends skinview3d.PlayerAnimation {
    constructor() {
        super();
        this.strokeSound = new CycleSound('splash');
    }
    animate(player) {
        const t = this.progress * 4.5;
        player.rotation.x = Math.PI / 2 * 0.92;
        player.position.y = Math.sin(t * 2) * 0.5;
        player.skin.head.rotation.x = -0.85;
        player.skin.rightArm.rotation.x = t;
        player.skin.leftArm.rotation.x = t + Math.PI;
        player.skin.rightArm.rotation.z = -0.15;
        player.skin.leftArm.rotation.z = 0.15;
        player.skin.rightLeg.rotation.x = Math.sin(t * 2) * 0.45;
        player.skin.leftLeg.rotation.x = Math.sin(t * 2 + Math.PI) * 0.45;
        player.skin.body.rotation.z = Math.sin(t) * 0.12;
        if (player.cape) player.cape.rotation.x = 0.4 + Math.sin(t * 2) * 0.08;
        this.strokeSound.tick(t / Math.PI);
    }
}

//旋转跳：起跳的同时转一整圈，落地小停顿再跳
class SpinJumpAnimation extends skinview3d.PlayerAnimation {
    constructor() {
        super();
        this.jumpSound = new CycleSound('jump');
        this.landSound = new CycleSound('land');
    }
    animate(player) {
        const cycle = 1.4;
        const phase = (this.progress % cycle) / cycle;
        const jumpPhase = Math.min(phase / 0.72, 1);
        const height = Math.sin(jumpPhase * Math.PI) * 7;
        player.position.y = height;
        player.rotation.y = jumpPhase * Math.PI * 2;
        const air = Math.sin(jumpPhase * Math.PI);
        player.skin.rightArm.rotation.z = -0.25 - air * 1.15;
        player.skin.leftArm.rotation.z = 0.25 + air * 1.15;
        player.skin.rightArm.rotation.x = -air * 0.5;
        player.skin.leftArm.rotation.x = -air * 0.5;
        player.skin.rightLeg.rotation.x = air * 0.55;
        player.skin.leftLeg.rotation.x = -air * 0.55;
        player.skin.head.rotation.x = -air * 0.15;
        this.jumpSound.tick(this.progress / cycle);
        this.landSound.tick((this.progress - cycle * 0.72) / cycle);
    }
}

//举手奔跑：双手举高高地跑
class HandsUpRunningAnimation extends skinview3d.PlayerAnimation {
    animate(player) {
        const t = 15 * this.progress + Math.PI / 2;
        player.skin.leftLeg.rotation.x = 1.3 * Math.cos(t + Math.PI);
        player.skin.rightLeg.rotation.x = 1.3 * Math.cos(t);
        player.skin.leftArm.rotation.z = Math.PI - 0.25 + Math.sin(t) * 0.18;
        player.skin.rightArm.rotation.z = -Math.PI + 0.25 + Math.sin(t + Math.PI) * 0.18;
        player.skin.leftArm.rotation.x = Math.cos(t) * 0.25;
        player.skin.rightArm.rotation.x = Math.cos(t + Math.PI) * 0.25;
        player.position.y = Math.abs(Math.cos(t)) * 1.2;
        player.rotation.z = 0.03 * Math.cos(t + Math.PI);
        player.skin.head.rotation.x = -0.12;
        if (player.cape) player.cape.rotation.x = 0.1 * Math.sin(2 * t) + 0.3 * Math.PI;
    }
}

//举手跳跃：原地蹦跳，双手举高，落地屈膝缓冲
class HandsUpJumpingAnimation extends skinview3d.PlayerAnimation {
    constructor() {
        super();
        this.jumpSound = new CycleSound('jump');
        this.landSound = new CycleSound('land');
    }
    animate(player) {
        const cycle = 0.9;
        const phase = (this.progress % cycle) / cycle;
        const air = Math.sin(phase * Math.PI);
        player.position.y = air * 5.5;
        player.skin.leftArm.rotation.z = Math.PI - 0.35 + air * 0.3;
        player.skin.rightArm.rotation.z = -Math.PI + 0.35 - air * 0.3;
        player.skin.leftLeg.rotation.x = air * 0.5 - (1 - air) * 0.18;
        player.skin.rightLeg.rotation.x = -air * 0.5 - (1 - air) * 0.18;
        player.skin.body.rotation.x = (1 - air) * 0.16;
        player.skin.head.rotation.x = -air * 0.18;
        this.jumpSound.tick(this.progress / cycle);
        this.landSound.tick((this.progress - cycle * 0.92) / cycle);
    }
}

//坐姿基底（坐姿与「邦友的酒」共用）：双腿前抬 -π/2、微开 ±0.08，
//叠反相 swing 抖动；双臂 -π/3 + 0.6*swing、外张 ±0.05。
//参数参考 FCL（GPL-3.0）spin_jump 的坐姿部分，借鉴重写。
//恒定下沉沿用 ZyNova 贴地校准值 -5.2，不做跳跃位移。
const SEATED_SINK_Y = -5.2;
function applySeatedPose(player, swing) {
    player.position.y = SEATED_SINK_Y;
    player.skin.rightLeg.rotation.x = -Math.PI / 2 + swing;
    player.skin.leftLeg.rotation.x = -Math.PI / 2 - swing;
    player.skin.rightLeg.rotation.z = -0.08;
    player.skin.leftLeg.rotation.z = 0.08;
    player.skin.rightArm.rotation.x = -Math.PI / 3 + 0.6 * swing;
    player.skin.leftArm.rotation.x = -Math.PI / 3 + 0.6 * swing;
    player.skin.rightArm.rotation.z = -0.05;
    player.skin.leftArm.rotation.z = 0.05;
    player.skin.body.rotation.x = 0;
    player.skin.body.rotation.z = 0;
    player.skin.head.rotation.x = 0;
    player.skin.head.rotation.y = 0;
    player.skin.head.rotation.z = 0;
    if (player.cape) player.cape.rotation.x = 0.25;
}

//坐姿（单独条目保留）：只坐 + 轻抖，不自转、不压扁。
class SittingAnimation extends skinview3d.PlayerAnimation {
    constructor() {
        super();
        this.playedSitSound = false;
    }
    animate(player) {
        const t = this.progress;
        if (!this.playedSitSound) {
            playModelSound('sit');
            this.playedSitSound = true;
        }
        const swing = 0.12 * Math.sin(Math.PI * t / 0.45);
        applySeatedPose(player, swing);
    }
}

//「邦友的酒」：坐姿抖动 + 匀速自转 + 果冻压扁，同一个动画
//（参数参考 FCL（GPL-3.0）spin_jump，借鉴重写，未复制代码）：
//- 自转 1.5π rad/s（0.75 圈/s）；
//- swing = 0.12*sin(πt/0.45)，腿/臂姿态见 applySeatedPose；
//- bounce b = |sin(πt/0.45)|，scaleY = 0.68 + 0.44b（0.68~1.12），
//  scaleXZ = 1.30 - 0.30b（1.30~1.00），以模型原点（脚底）为支点；
//- 无跳跃位移，恒定下沉 SEATED_SINK_Y（ZyNova 贴地校准）。
class FriendWineAnimation extends skinview3d.PlayerAnimation {
    constructor() {
        super();
        this.bounceSound = new CycleSound('bounce');
    }
    animate(player) {
        const t = this.progress;
        const swing = 0.12 * Math.sin(Math.PI * t / 0.45);
        applySeatedPose(player, swing);
        player.rotation.y = t * 1.5 * Math.PI;
        const bounce = Math.abs(Math.sin(Math.PI * t / 0.45));
        const scaleY = 0.68 + 0.44 * bounce;
        const scaleXZ = 1.30 - 0.30 * bounce;
        player.scale.set(scaleXZ, scaleY, scaleXZ);
        this.bounceSound.tick(t / 0.45);
    }
}

//待机随机变体：基础待机 8~15 秒后随机插播一个变体动作
//（挥手/旋转跳/举手跳跃/坐姿/受击，避开上一次），播完回待机。
class IdleVariantsAnimation extends skinview3d.PlayerAnimation {
    constructor() {
        super();
        this.idle = new IdleAnimation();
        this.variant = null;
        this.variantName = null;
        this.variantEnd = 0;
        this.lastVariantName = null;
        this.nextVariantAt = 8 + Math.random() * 7;
        this.variantFactories = {
            wave: () => new skinview3d.WaveAnimation(),
            spinJump: () => new SpinJumpAnimation(),
            handsUpJump: () => new HandsUpJumpingAnimation(),
            sitting: () => new SittingAnimation(),
            hit: () => new skinview3d.HitAnimation()
        };
        this.variantDurations = {
            wave: 2.4,
            spinJump: 2.8,
            handsUpJump: 2.7,
            sitting: 3.6,
            hit: 1.6
        };
    }
    animate(player, delta) {
        const now = this.progress;
        if (!this.variant && now >= this.nextVariantAt) {
            const names = Object.keys(this.variantFactories)
                .filter((name) => name !== this.lastVariantName);
            const name = names[Math.floor(Math.random() * names.length)];
            this.variantName = name;
            this.lastVariantName = name;
            this.variant = this.variantFactories[name]();
            this.variantEnd = now + this.variantDurations[name];
            resetModelPose(player);
            if (name === 'wave') playModelSound('wave');
            if (name === 'hit') playModelSound('hit');
            if (name === 'spinJump') playModelSound('whoosh');
        }
        if (this.variant) {
            if (now >= this.variantEnd) {
                this.variant = null;
                this.variantName = null;
                this.nextVariantAt = now + 8 + Math.random() * 7;
                resetModelPose(player);
                this.idle.reset();
            } else {
                this.variant.progress += delta;
                this.variant.animate(player, delta);
                return;
            }
        }
        this.idle.animate(player, delta);
    }
}


function startAnim(name, speed) {
    if (typeof name !== 'string' || name.trim() === '') {
        console.warn('The animation name must be a non-empty string');
        return;
    }

    let speed0 = null;
    if (typeof speed === 'number' && !isNaN(speed) && speed > 0) {
        speed0 = speed;
    }

    let anim;
    switch (name) {
        case "DefaultIdle":
            anim = new skinview3d.IdleAnimation();
            break;
        case "NewIdle":
            anim = new IdleAnimation();
            break;
        case "Walking":
            anim = new skinview3d.WalkingAnimation();
            break;
        case "Running":
            anim = new skinview3d.RunningAnimation();
            break;
        case "Flying":
            anim = new skinview3d.FlyingAnimation();
            break;
        case "Wave":
            anim = new skinview3d.WaveAnimation();
            break;
        case "Crouch":
            anim = new skinview3d.CrouchAnimation();
            break;
        case "Hit":
            anim = new skinview3d.HitAnimation();
            break;
        case "Swimming":
            anim = new SwimmingAnimation();
            break;
        case "SpinJump":
            anim = new SpinJumpAnimation();
            break;
        case "HandsUpRunning":
            anim = new HandsUpRunningAnimation();
            break;
        case "HandsUpJumping":
            anim = new HandsUpJumpingAnimation();
            break;
        case "Sitting":
            anim = new SittingAnimation();
            break;
        case "FriendWine":
            anim = new FriendWineAnimation();
            break;
        case "IdleVariants":
            anim = new IdleVariantsAnimation();
            break;
        default:
            return;
    }

    if (skinViewer.playerObject) {
        //切换动画先复位关节/位移/旋转/缩放，避免上一动画的
        //坐姿腿、自转角或压扁缩放残留到新动画
        resetModelPose(skinViewer.playerObject);
    }
    skinViewer.animation = anim;
    //动画配套音效：受击/挥手在起播时响一次
    if (name === "Hit") playModelSound('hit');
    if (name === "Wave") playModelSound('wave');
    if (name === "SpinJump") playModelSound('whoosh');
    if (speed0 !== null && skinViewer.animation) {
        skinViewer.animation.speed = speed0;
    }
}

skinViewer.controls.enableRotate = true;
skinViewer.controls.enableZoom = false;
skinViewer.controls.enablePan = false;

//记录默认的相机位置和控制器目标点
const defaultCameraPos = skinViewer.camera.position.clone();
const defaultControlsTarget = skinViewer.controls.target.clone();

function updateDefaultCameraPosition() {
    defaultCameraPos.copy(skinViewer.camera.position);
    defaultControlsTarget.copy(skinViewer.controls.target);
}

function setAzimuthAndPitch(azimuthDeg, pitchDeg, distance = 60) {
    const controls = skinViewer.controls;
    const target = controls.target;

    const azimuth = azimuthDeg * Math.PI / 180;
    const pitch = pitchDeg * Math.PI / 180;

    const x = distance * Math.cos(pitch) * Math.sin(azimuth);
    const y = distance * Math.sin(pitch);
    const z = distance * Math.cos(pitch) * Math.cos(azimuth);

    skinViewer.camera.position.set(target.x + x, target.y + y, target.z + z);
    controls.update();

    updateDefaultCameraPosition();
}

setAzimuthAndPitch(0, 10);

// 确保 OrbitControls 也有相同的目标点，覆盖默认的 lookAt
if (skinViewer.controls) {
    skinViewer.controls.update();
} else if (skinViewer.camera.lookAt) {
    skinViewer.camera.lookAt(0, 16, 0);
}

let resetAnimationId = null;

// 监听容器的双击事件
container.addEventListener("dblclick", () => {
    // 如果已经在回正动画中，先取消之前的动画
    if (resetAnimationId) {
        cancelAnimationFrame(resetAnimationId);
    }

    // 指数衰减速率（与帧率无关）
    // 物理含义：每秒缩短至剩余距离的 e^(-DECAY)，DECAY=8 时约 0.03%
    const DECAY = 6;

    let lastTime = performance.now();

    const animateReset = (now) => {
        // 计算真实帧间隔（秒），并钳制防止页面切换后跳帧
        const rawDt = (now - lastTime) / 1000;
        const dt = Math.min(rawDt, 0.1);
        lastTime = now;

        // 时间驱动的指数衰减系数，与帧率无关
        const alpha = 1 - Math.exp(-DECAY * dt);

        // Target lerp（直接操作 xyz）
        const t = skinViewer.controls.target;
        const dst = defaultControlsTarget;
        t.x += (dst.x - t.x) * alpha;
        t.y += (dst.y - t.y) * alpha;
        t.z += (dst.z - t.z) * alpha;

        // 当前相机相对 target 的偏移
        const cam = skinViewer.camera.position;
        const ox = cam.x - t.x;
        const oy = cam.y - t.y;
        const oz = cam.z - t.z;

        const dx = defaultCameraPos.x - dst.x;
        const dy = defaultCameraPos.y - dst.y;
        const dz = defaultCameraPos.z - dst.z;

        // 转球坐标
        const curR   = Math.sqrt(ox*ox + oy*oy + oz*oz);
        const defR   = Math.sqrt(dx*dx + dy*dy + dz*dz);
        const curPhi = Math.asin(Math.max(-1, Math.min(1, oy / curR)));
        const defPhi = Math.asin(Math.max(-1, Math.min(1, dy / defR)));
        const curTheta = Math.atan2(oz, ox);
        const defTheta = Math.atan2(dz, dx);

        // 方位角走最短路径
        let dTheta = defTheta - curTheta;
        if (dTheta >  Math.PI) dTheta -= 2 * Math.PI;
        if (dTheta < -Math.PI) dTheta += 2 * Math.PI;

        // 插值
        const nextR     = curR   + (defR   - curR)   * alpha;
        const nextPhi   = curPhi + (defPhi - curPhi)  * alpha;
        const nextTheta = curTheta + dTheta * alpha;

        // 转回笛卡尔坐标
        const cosPhi = Math.cos(nextPhi);
        cam.x = t.x + nextR * cosPhi * Math.cos(nextTheta);
        cam.y = t.y + nextR * Math.sin(nextPhi);
        cam.z = t.z + nextR * cosPhi * Math.sin(nextTheta);

        skinViewer.controls.update();

        // 终止判断
        const dpx = cam.x - defaultCameraPos.x;
        const dpy = cam.y - defaultCameraPos.y;
        const dpz = cam.z - defaultCameraPos.z;
        const distPos = Math.sqrt(dpx*dpx + dpy*dpy + dpz*dpz);

        const ttx = t.x - dst.x;
        const tty = t.y - dst.y;
        const ttz = t.z - dst.z;
        const distTarget = Math.sqrt(ttx*ttx + tty*tty + ttz*ttz);

        if (distPos > 0.05 || distTarget > 0.05) {
            resetAnimationId = requestAnimationFrame(animateReset);
        } else {
            cam.x = defaultCameraPos.x;
            cam.y = defaultCameraPos.y;
            cam.z = defaultCameraPos.z;
            t.x = dst.x; t.y = dst.y; t.z = dst.z;
            skinViewer.controls.update();
            resetAnimationId = null;
        }
    };

    // 启动动画（rAF 传入的时间戳与 performance.now() 同源）
    resetAnimationId = requestAnimationFrame(animateReset);
});

// 如果用户在回正动画播放时主动拖拽了模型，打断回正动画
if (skinViewer.controls) {
    skinViewer.controls.addEventListener("start", () => {
        if (resetAnimationId) {
            cancelAnimationFrame(resetAnimationId);
            resetAnimationId = null;
        }
    });
}

function resize() {
    const w = getWidth();
    const h = getHeight();
    if (w > 0 && h > 0) {
        skinViewer.width = w;
        skinViewer.height = h;
    }
}

window.addEventListener('resize', resize);
setTimeout(resize, 100);
setTimeout(resize, 500);

function loadSkin(skinUrl, model = "auto-detect") {
    skinViewer.loadSkin(skinUrl, { model: model });
}

function loadCape(capeUrl) {
    skinViewer.loadCape(capeUrl);
}

function stopAnim() {
    skinViewer.animation = null;
    if (skinViewer.playerObject) {
        resetModelPose(skinViewer.playerObject);
    }
}

function setAutoRotate(enabled, speed) {
    if (skinViewer.controls) {
        skinViewer.controls.autoRotate = !!enabled;
        skinViewer.controls.autoRotateSpeed =
            (typeof speed === 'number' && isFinite(speed) && speed > 0) ? speed : 1.2;
    }
}

//皮肤外层（第二层）显隐：主界面人物模型设置面板的开关。
//skinview3d 的 PlayerObject 暴露 setOuterLayerVisible，
//只切外层网格可见性，换皮肤纹理后仍然有效。
function setOuterLayerVisible(visible) {
    if (skinViewer.playerObject && skinViewer.playerObject.skin) {
        skinViewer.playerObject.skin.setOuterLayerVisible(!!visible);
    }
}

//点击弹跳（默认开，面板可关；参数参考 FCL（GPL-3.0）点击
//弹跳，借鉴重写）：按下到抬起 <250ms 且位移小才触发；
//1 秒阻尼脉冲，scaleY 最低 0.92、scaleX 最高 1.04，
//过冲部分裁掉（缩放不越过 1 的另一侧）。用画布 CSS 缩放
//实现，与 3D 动画的模型缩放叠乘（互不覆盖），支点在脚底。
//拖动旋转与双击回正（dblclick）不受影响。
let tapSquashEnabled = true;
let tapDownTime = 0;
let tapDownX = 0;
let tapDownY = 0;
let squashAnimationId = null;

function setTapSquash(enabled) {
    tapSquashEnabled = !!enabled;
    if (!tapSquashEnabled) {
        if (squashAnimationId) cancelAnimationFrame(squashAnimationId);
        squashAnimationId = null;
        skinViewer.canvas.style.transform = '';
    }
}

container.addEventListener('pointerdown', (event) => {
    tapDownTime = performance.now();
    tapDownX = event.clientX;
    tapDownY = event.clientY;
});

container.addEventListener('pointerup', (event) => {
    const dt = performance.now() - tapDownTime;
    const dx = event.clientX - tapDownX;
    const dy = event.clientY - tapDownY;
    if (dt >= 250 || dx * dx + dy * dy > 100) return;
    //点击音效（默认开，面板可关）
    playModelSound(tapSquashEnabled ? 'squash' : 'click');
    if (!tapSquashEnabled) return;
    if (squashAnimationId) cancelAnimationFrame(squashAnimationId);
    const canvas = skinViewer.canvas;
    canvas.style.transformOrigin = '50% 100%';
    const start = performance.now();
    const DURATION = 1000;
    const animateSquash = (now) => {
        const progress = Math.min((now - start) / DURATION, 1);
        //阻尼脉冲：前 12% 压到最低点，之后指数衰减的余弦脉冲，
        //负半周裁为 0（不越过原尺寸过冲）
        let squash;
        if (progress < 0.12) {
            squash = Math.sin(progress / 0.12 * Math.PI / 2);
        } else {
            const tail = progress - 0.12;
            squash = Math.exp(-4 * tail) *
                Math.max(0, Math.cos(tail * Math.PI * 4));
        }
        const scaleY = 1 - 0.08 * squash;
        const scaleX = 1 + 0.04 * squash;
        canvas.style.transform = `scale(${scaleX}, ${scaleY})`;
        if (progress < 1) {
            squashAnimationId = requestAnimationFrame(animateSquash);
        } else {
            canvas.style.transform = '';
            squashAnimationId = null;
        }
    };
    squashAnimationId = requestAnimationFrame(animateSquash);
});
