const container = document.getElementById("skin-container");

const getWidth = () => container.clientWidth || window.innerWidth || 300;
const getHeight = () => container.clientHeight || window.innerHeight || 400;

const skinViewer = new skinview3d.SkinViewer({
    canvas: document.createElement("canvas"),
    width: getWidth(),
    height: getHeight()
});

//彩蛋层容器：画布包一层，方便连点转圈/摇一摇晃动与
//点击压扁的画布缩放叠乘，互不覆盖
const modelWrap = document.createElement('div');
modelWrap.id = 'model-wrap';
modelWrap.appendChild(skinViewer.canvas);
container.appendChild(modelWrap);
const eggOverlay = document.createElement('div');
eggOverlay.id = 'egg-overlay';
container.appendChild(eggOverlay);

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

//音效清单：点击（与 FCL 点击音效口径一致，默认开可关）/
//受击 / 挥手 / 水花（游泳）/ 旋转呼啸 / 跳跃 / 落地。
//「邦友的酒」动画本身静音（与 FCL 一致），无周期弹跳音。
function playModelSound(name) {
    if (!modelSoundEnabled) return;
    switch (name) {
        case 'click':
            synthTone(880, 660, 0.07, 'triangle', 0.08);
            break;
        case 'hit':
            synthNoise(0.12, 900, 300, 0.16);
            synthTone(160, 60, 0.15, 'sine', 0.16);
            break;
        case 'wave':
            synthNoise(0.28, 600, 1400, 0.05);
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
    }
}

// ============================================================
// 人物模型动画预设（动画集与参数参考 Fold Craft Launcher
// （FCL，GPL-3.0），借鉴重写）
// FCL 的动画集：待机/行走/奔跑/潜行/举手奔跑/举手跳跃/
// 游泳/飞行/受击/挥手 +「邦友的酒」（其 spin_jump：坐姿抖动 +
// 匀速自转 + 果冻压扁是同一个动画；FCL 没有单独的坐姿条目，
// 也没有另一个旋转跳条目，坐姿只出现在「邦友的酒」里）。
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

//坐姿基底（「邦友的酒」专用，与 FCL 一致无单独坐姿条目）：双腿前抬 -π/2、微开 ±0.08，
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

//「邦友的酒」：坐姿抖动 + 匀速自转 + 果冻压扁，同一个动画
//（参数参考 FCL（GPL-3.0）spin_jump，借鉴重写，未复制代码）：
//- 自转 1.5π rad/s（0.75 圈/s）；
//- swing = 0.12*sin(πt/0.45)，腿/臂姿态见 applySeatedPose；
//- bounce b = |sin(πt/0.45)|，scaleY = 0.68 + 0.44b（0.68~1.12），
//  scaleXZ = 1.30 - 0.30b（1.30~1.00），以模型原点（脚底）为支点；
//- 无跳跃位移，恒定下沉 SEATED_SINK_Y（ZyNova 贴地校准）。
class FriendWineAnimation extends skinview3d.PlayerAnimation {
    animate(player) {
        const t = this.progress;
        const swing = 0.12 * Math.sin(Math.PI * t / 0.45);
        applySeatedPose(player, swing);
        player.rotation.y = t * 1.5 * Math.PI;
        const bounce = Math.abs(Math.sin(Math.PI * t / 0.45));
        const scaleY = 0.68 + 0.44 * bounce;
        const scaleXZ = 1.30 - 0.30 * bounce;
        player.scale.set(scaleXZ, scaleY, scaleXZ);
    }
}

//隐藏动画「星光舞」：「邦友的酒」连续播放满 1 分钟解锁
//（解锁判定与条目显隐在原生侧，见 NewLaunchCard 与
//PlayerModelSettingsDialog）。自转 + 蹦跳 + 双手挥舞。
class HiddenDanceAnimation extends skinview3d.PlayerAnimation {
    animate(player) {
        const t = this.progress;
        player.rotation.y = t * Math.PI * 2 / 1.2;
        player.position.y = Math.abs(Math.sin(t * Math.PI / 0.6)) * 4;
        const wave = Math.sin(t * Math.PI * 2 / 0.6);
        player.skin.rightArm.rotation.z = -2.6 + wave * 0.5;
        player.skin.leftArm.rotation.z = 2.6 - wave * 0.5;
        player.skin.rightArm.rotation.x = wave * 0.4;
        player.skin.leftArm.rotation.x = -wave * 0.4;
        player.skin.rightLeg.rotation.x = wave * 0.6;
        player.skin.leftLeg.rotation.x = -wave * 0.6;
        player.skin.head.rotation.z = wave * 0.12;
        if (player.cape) player.cape.rotation.x = 0.5 + wave * 0.15;
    }
}

//待机随机变体：基础待机 8~15 秒后随机插播一个变体动作
//（挥手/举手跳跃/受击，避开上一次），播完回待机。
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
            handsUpJump: () => new HandsUpJumpingAnimation(),
            hit: () => new skinview3d.HitAnimation()
        };
        this.variantDurations = {
            wave: 2.4,
            handsUpJump: 2.7,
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


let baseAnimationSpeed = 1;
let eggSpeedFactor = 1;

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
        case "HandsUpRunning":
            anim = new HandsUpRunningAnimation();
            break;
        case "HandsUpJumping":
            anim = new HandsUpJumpingAnimation();
            break;
        //旧版条目名兼容：FCL 无单独坐姿/旋转跳，
        //旧名一律落到「邦友的酒」（FCL 的 spin_jump）
        case "SpinJump":
        case "Sitting":
        case "HiddenDance":
            anim = new HiddenDanceAnimation();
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
    baseAnimationSpeed = speed0 !== null ? speed0 : 1;
    if (skinViewer.animation) {
        skinViewer.animation.speed =
            baseAnimationSpeed * eggSpeedFactor;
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
//瞬间压到 scaleY 0.92（scaleX 最高 1.04），随后阻尼弹簧
//回弹（阻尼系数 10、角频率 24 rad/s），允许过冲拉伸越过
//原尺寸，1 秒截断。用画布 CSS 缩放实现，与 3D 动画的
//模型缩放叠乘（互不覆盖），支点在脚底。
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
    playModelSound('click');
    registerEggTap();
    if (!tapSquashEnabled) return;
    if (squashAnimationId) cancelAnimationFrame(squashAnimationId);
    const canvas = skinViewer.canvas;
    canvas.style.transformOrigin = '50% 100%';
    const start = performance.now();
    const DURATION = 1000;
    const animateSquash = (now) => {
        const progress = Math.min((now - start) / DURATION, 1);
        //阻尼弹簧：t=0 瞬间压满（squash=1），随后
        //exp(-10t)*cos(24t) 衰减振荡，负半周即过冲拉伸
        const elapsed = progress * (DURATION / 1000);
        const squash = Math.exp(-10 * elapsed) *
            Math.cos(24 * elapsed);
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


// ============================================================
// 彩蛋（纯视觉/音效，不碰启动路径）：
// 圣诞帽（12 月 20 日至 1 月 1 日自动戴、过期自动摘）、
// 连点模型 10 次转圈冒星星、深夜打哈欠、摇一摇晃人物、
// 低电量动作变慢。隐藏动画解锁在原生侧计时。
// ============================================================
const eggBubble = document.createElement('div');
eggBubble.id = 'egg-bubble';
eggOverlay.appendChild(eggBubble);
let eggBubbleTimer = null;
function showEggBubble(text, ms = 2600) {
    eggBubble.textContent = text;
    eggBubble.style.opacity = '1';
    if (eggBubbleTimer) clearTimeout(eggBubbleTimer);
    eggBubbleTimer = setTimeout(() => {
        eggBubble.style.opacity = '0';
    }, ms);
}

//--- 圣诞帽：SVG 叠加层，每帧按头部三维位置投影定位 ---
const eggHat = document.createElement('div');
eggHat.id = 'egg-hat';
eggHat.innerHTML =
    '<svg viewBox="0 0 100 80" width="100%" height="100%">' +
    '<path d="M18 68 Q22 22 62 8 Q88 2 92 20 Q70 26 66 44 L74 68 Z" fill="#d8262c"/>' +
    '<rect x="12" y="62" width="68" height="14" rx="7" fill="#ffffff"/>' +
    '<circle cx="92" cy="22" r="10" fill="#ffffff"/></svg>';
eggOverlay.appendChild(eggHat);

function isChristmasSeason(now = new Date()) {
    const month = now.getMonth();
    const day = now.getDate();
    return (month === 11 && day >= 20) || (month === 0 && day === 1);
}

//把世界坐标点投影到容器像素坐标（手动乘矩阵，不依赖 THREE 全局）
function projectToContainer(x, y, z) {
    const camera = skinViewer.camera;
    if (!camera || !camera.matrixWorldInverse || !camera.projectionMatrix) {
        return null;
    }
    const view = camera.matrixWorldInverse.elements;
    const proj = camera.projectionMatrix.elements;
    const vx = view[0] * x + view[4] * y + view[8] * z + view[12];
    const vy = view[1] * x + view[5] * y + view[9] * z + view[13];
    const vz = view[2] * x + view[6] * y + view[10] * z + view[14];
    const vw = view[3] * x + view[7] * y + view[11] * z + view[15];
    const cx = proj[0] * vx + proj[4] * vy + proj[8] * vz + proj[12] * vw;
    const cy = proj[1] * vx + proj[5] * vy + proj[9] * vz + proj[13] * vw;
    const cw = proj[3] * vx + proj[7] * vy + proj[11] * vz + proj[15] * vw;
    if (!cw || cw <= 0) return null;
    return {
        x: (cx / cw * 0.5 + 0.5) * container.clientWidth,
        y: (-cy / cw * 0.5 + 0.5) * container.clientHeight
    };
}

function updateEggHat() {
    if (!isChristmasSeason()) {
        eggHat.style.display = 'none';
        return;
    }
    const head = skinViewer.playerObject &&
        skinViewer.playerObject.skin &&
        skinViewer.playerObject.skin.head;
    if (!head || !head.matrixWorld) {
        eggHat.style.display = 'none';
        return;
    }
    const e = head.matrixWorld.elements;
    const center = projectToContainer(e[12], e[13], e[14]);
    const top = projectToContainer(e[12], e[13] + 8, e[14]);
    if (!center || !top) {
        eggHat.style.display = 'none';
        return;
    }
    const headPx = Math.max(24, Math.abs(center.y - top.y));
    const hatW = headPx * 1.5;
    const hatH = hatW * 0.8;
    eggHat.style.display = 'block';
    eggHat.style.width = hatW + 'px';
    eggHat.style.height = hatH + 'px';
    eggHat.style.left = (center.x - hatW / 2) + 'px';
    eggHat.style.top = (top.y - hatH * 0.72) + 'px';
    eggHat.style.transform = 'rotate(-10deg)';
}
(function eggHatLoop() {
    try { updateEggHat(); } catch (e) { /* 彩蛋失败不影响模型 */ }
    requestAnimationFrame(eggHatLoop);
})();

//--- 连点 10 次：转圈 + 星星 ---
let eggTapCount = 0;
let eggTapLastAt = 0;
function registerEggTap() {
    const now = performance.now();
    eggTapCount = (now - eggTapLastAt <= 1200) ? eggTapCount + 1 : 1;
    eggTapLastAt = now;
    if (eggTapCount < 10) return;
    eggTapCount = 0;
    playModelSound('whoosh');
    showEggBubble('晕乎乎…');
    modelWrap.classList.remove('egg-dizzy');
    void modelWrap.offsetWidth;
    modelWrap.classList.add('egg-dizzy');
    setTimeout(() => modelWrap.classList.remove('egg-dizzy'), 1700);
    const cx = container.clientWidth / 2;
    const cy = container.clientHeight * 0.32;
    for (let i = 0; i < 16; i++) {
        const star = document.createElement('div');
        star.className = 'egg-star';
        star.textContent = '✦';
        const angle = Math.random() * Math.PI * 2;
        const dist = 50 + Math.random() * 90;
        star.style.left = cx + 'px';
        star.style.top = cy + 'px';
        star.style.setProperty('--dx', Math.cos(angle) * dist + 'px');
        star.style.setProperty('--dy', Math.sin(angle) * dist - 30 + 'px');
        eggOverlay.appendChild(star);
        setTimeout(() => star.remove(), 1500);
    }
}

//--- 深夜打哈欠：23 点至次日 5 点，约每 45 秒冒一次 ---
function checkLateNightYawn() {
    const hour = new Date().getHours();
    if (hour >= 23 || hour < 5) {
        showEggBubble('哈欠…这么晚还不睡 Zzz', 3400);
    }
}
setInterval(checkLateNightYawn, 45000);
setTimeout(checkLateNightYawn, 4000);

//--- 摇一摇：晃人物（设备不支持传感器时静默无事） ---
let lastShakeAt = 0;
let lastAccel = null;
window.addEventListener('devicemotion', (event) => {
    const acc = event.accelerationIncludingGravity;
    if (!acc || acc.x === null) return;
    const magnitude = Math.sqrt(acc.x * acc.x + acc.y * acc.y + acc.z * acc.z);
    if (lastAccel !== null &&
        Math.abs(magnitude - lastAccel) > 16 &&
        performance.now() - lastShakeAt > 2200) {
        lastShakeAt = performance.now();
        showEggBubble('晃晕了…');
        modelWrap.classList.remove('egg-wobble');
        void modelWrap.offsetWidth;
        modelWrap.classList.add('egg-wobble');
        setTimeout(() => modelWrap.classList.remove('egg-wobble'), 1300);
    }
    lastAccel = magnitude;
});

//--- 低电量：电量低于 15% 且未充电时动作变慢 ---
if (navigator.getBattery) {
    navigator.getBattery().then((battery) => {
        let warned = false;
        const update = () => {
            const low = battery.level < 0.15 && !battery.charging;
            eggSpeedFactor = low ? 0.5 : 1;
            if (skinViewer.animation) {
                skinViewer.animation.speed =
                    baseAnimationSpeed * eggSpeedFactor;
            }
            if (low && !warned) {
                warned = true;
                showEggBubble('电量不足，动作都变慢了…', 3400);
            }
            if (!low) warned = false;
        };
        battery.addEventListener('levelchange', update);
        battery.addEventListener('chargingchange', update);
        update();
    }).catch(() => { /* 不支持就当没有这个彩蛋 */ });
}
