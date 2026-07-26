<template>
  <main class="app-shell" :class="`mode-${viewMode}`">
    <div class="ambient-grid" aria-hidden="true"></div>

    <aside class="side-nav">
      <div class="brand-block">
        <div class="brand-mark">
          <Route :size="24" />
        </div>
        <div class="brand-copy">
          <strong>{{ themeProfile.brand }}</strong>
          <span>{{ themeProfile.subtitle }}</span>
        </div>
      </div>

      <nav class="nav-list" aria-label="主导航">
        <div v-for="group in navGroups" :key="group.title" class="nav-group">
          <span class="nav-group-title">{{ group.title }}</span>
          <button
            v-for="item in group.items"
            :key="item.label"
            class="nav-item"
            :class="{ active: item.active }"
            type="button"
            @click="handleNavItem(item)"
          >
            <component :is="item.icon" :size="19" />
            <span>{{ item.label }}</span>
            <i v-if="item.badge">{{ item.badge }}</i>
          </button>
        </div>
      </nav>

      <div class="side-footer">
        <div class="system-card">
          <img class="system-image" :src="themeProfile.systemImage" alt="旅行系统状态" />
          <span class="status-dot online"></span>
          <div>
            <strong>{{ themeProfile.runtimeTitle }}</strong>
            <small>{{ apiBaseLabel }}</small>
          </div>
        </div>
        <button class="user-chip" type="button">
          <span class="avatar">{{ themeProfile.avatar }}</span>
          <span>{{ themeProfile.user }}</span>
          <ChevronDown :size="16" />
        </button>
      </div>
    </aside>

    <section class="app-workspace">
      <header class="command-bar">
        <img class="hero-image" :src="themeProfile.heroImage" :alt="themeProfile.heroAlt" />
        <div class="command-main">
          <div class="eyebrow">
            <span class="pulse-dot"></span>
            <span>{{ themeProfile.eyebrow }}</span>
            <span class="eyebrow-status">{{ planStatusLabel }}</span>
          </div>
          <div class="title-row">
            <h1>{{ structuredResult?.title || heroTitle }}</h1>
            <span class="plan-id">{{ activeRecordId ? `#${activeRecordId}` : themeProfile.planCode }}</span>
          </div>
          <p>{{ themeProfile.heroLead }} · {{ routeSubtitle }}</p>
          <div class="hero-chips">
            <span v-for="chip in heroChips" :key="chip">
              <Sparkles :size="14" />
              {{ chip }}
            </span>
          </div>
        </div>

        <div class="command-actions">
          <div class="mode-switch" aria-label="界面模式">
            <button
              v-for="mode in modes"
              :key="mode.key"
              type="button"
              :class="{ active: viewMode === mode.key }"
              @click="viewMode = mode.key"
            >
              {{ mode.label }}
            </button>
          </div>
          <button type="button" class="action-button ghost" @click="openHistoryPanel">
            <History :size="17" />
            <span>历史</span>
          </button>
          <button type="button" class="action-button" @click="generatePlan" :disabled="loading">
            <RefreshCw :size="17" :class="{ spin: loading }" />
            <span>{{ loading ? themeProfile.runningLabel : themeProfile.primaryAction }}</span>
          </button>
          <button type="button" class="action-button" @click="exportMarkdown" :disabled="exportLoading || !activeRecordId">
            <ImageIcon :size="17" />
            <span>Markdown</span>
          </button>
          <button type="button" class="action-button" @click="exportStructuredJson" :disabled="exportLoading || !activeRecordId">
            <FileText :size="17" />
            <span>JSON</span>
          </button>
          <button type="button" class="share-button">
            <Link2 :size="17" />
            <span>分享</span>
          </button>
        </div>
        <div class="hero-weather">
          <CloudRain :size="24" />
          <strong>{{ themeProfile.temperature }}</strong>
          <span>{{ themeProfile.weatherLine }}</span>
        </div>
      </header>

      <section class="route-brief-strip" aria-label="当前规划摘要">
        <div v-for="metric in routeMetrics" :key="metric.label" class="route-brief-card">
          <img :src="metric.image" :alt="metric.label" />
          <div>
            <span>{{ metric.label }}</span>
            <strong>{{ metric.value }}</strong>
            <small>{{ metric.hint }}</small>
          </div>
        </div>
      </section>

      <section class="workspace-grid">
        <aside class="planner-panel">
          <div class="panel-heading">
            <span class="section-kicker">Plan Builder</span>
            <h2>智能规划输入</h2>
            <p>约束越清晰，Agent 输出越稳定。</p>
          </div>

          <form class="planner-form" @submit.prevent="generatePlan">
            <div class="form-card route-card">
              <div class="form-card-head">
                <Compass :size="18" />
                <span>路线核心</span>
              </div>
              <FieldRow label="出发城市" :icon="Home">
                <input v-model.trim="form.departureCity" placeholder="成都" />
              </FieldRow>
              <FieldRow label="目的地" :icon="MapPin">
                <input v-model.trim="form.destination" placeholder="重庆" />
              </FieldRow>
              <div class="preset-grid">
                <button
                  v-for="preset in destinationPresets"
                  :key="preset.destination"
                  type="button"
                  class="preset-card"
                  :class="{ selected: form.destination === preset.destination && form.departureCity === '成都' }"
                  @click="applyDestinationPreset(preset)"
                >
                  <img :src="preset.image" :alt="preset.destination" />
                  <span>{{ preset.destination }}</span>
                  <strong>{{ preset.days }} 天 · {{ preset.transport }}</strong>
                  <small>{{ preset.summary }}</small>
                </button>
              </div>
            </div>

            <div class="form-card">
              <div class="form-card-head">
                <Settings :size="18" />
                <span>旅行约束</span>
              </div>
              <div class="field-matrix">
                <FieldRow label="旅行天数" :icon="CalendarDays">
                  <select v-model.number="form.days">
                    <option v-for="day in dayOptions" :key="day" :value="day">{{ day }} 天</option>
                  </select>
                </FieldRow>
                <FieldRow label="预算" :icon="Wallet">
                  <select v-model="form.budget">
                    <option>800 元以内</option>
                    <option>1500 元以内</option>
                    <option>3000 元以内</option>
                    <option>5000 元以内</option>
                    <option>预算不限</option>
                  </select>
                </FieldRow>
                <FieldRow label="同行人" :icon="Users">
                  <select v-model="form.companions">
                    <option>独自</option>
                    <option>朋友</option>
                    <option>情侣</option>
                    <option>亲子</option>
                    <option>家庭</option>
                  </select>
                </FieldRow>
                <FieldRow label="旅行风格" :icon="Sparkles">
                  <select v-model="form.travelStyle">
                    <option>轻松不赶路</option>
                    <option>高性价比</option>
                    <option>深度体验</option>
                    <option>特种兵式</option>
                  </select>
                </FieldRow>
              </div>
            </div>

            <div class="form-card">
              <div class="form-card-head">
                <Heart :size="18" />
                <span>偏好画像</span>
              </div>
              <div class="preference-block">
                <span class="section-label">兴趣偏好</span>
                <div class="tag-grid">
                  <button
                    v-for="tag in interestOptions"
                    :key="tag"
                    type="button"
                    class="tag-button"
                    :class="{ selected: selectedInterests.includes(tag) }"
                    @click="toggleInterest(tag)"
                  >
                    {{ tag }}
                  </button>
                </div>
              </div>
              <div class="preference-block">
                <span class="section-label">交通方式</span>
                <div class="segmented-control">
                  <button
                    v-for="item in transportOptions"
                    :key="item.label"
                    type="button"
                    :class="{ selected: transportMode === item.label }"
                    @click="transportMode = item.label"
                  >
                    <component :is="item.icon" :size="16" />
                    <span>{{ item.label }}</span>
                  </button>
                </div>
              </div>
              <div class="preference-block">
                <span class="section-label">住宿偏好</span>
                <div class="tag-grid compact">
                  <button
                    v-for="tag in lodgingOptions"
                    :key="tag"
                    type="button"
                    class="tag-button"
                    :class="{ selected: lodgingTags.includes(tag) }"
                    @click="toggleTag(lodgingTags, tag)"
                  >
                    {{ tag }}
                  </button>
                </div>
              </div>
              <div class="preference-block">
                <span class="section-label">特殊要求</span>
                <div class="tag-grid compact">
                  <button
                    v-for="tag in specialOptions"
                    :key="tag"
                    type="button"
                    class="tag-button"
                    :class="{ selected: specialTags.includes(tag) }"
                    @click="toggleTag(specialTags, tag)"
                  >
                    {{ tag }}
                  </button>
                </div>
              </div>
            </div>

            <button class="generate-button" :disabled="loading">
              <LoaderCircle v-if="loading" :size="19" class="spin" />
              <Sparkles v-else :size="19" />
              <span>{{ loading ? 'Agent 正在编排' : '生成旅行规划' }}</span>
            </button>
          </form>
        </aside>

        <section class="itinerary-main" aria-label="结构化行程结果">
          <article class="module-card itinerary-card">
            <div class="canvas-head">
              <div>
                <span class="section-kicker">Travel Itinerary</span>
                <h2>行程结果</h2>
                <p>{{ structuredResult?.summary || itineraryNotice }}</p>
              </div>
              <div class="canvas-actions">
                <span class="status-pill" :class="planStatusClass">{{ planStatusLabel }}</span>
                <span class="export-pill">{{ exportStateLabel }}</span>
              </div>
            </div>

            <div v-if="structuredResult?.highlights?.length" class="highlight-strip">
              <span v-for="highlight in structuredResult.highlights.slice(0, 5)" :key="highlight">
                <Sparkles :size="14" />
                {{ highlight }}
              </span>
            </div>

            <div v-if="itineraryDays.length === 0" class="empty-canvas">
              <div class="empty-copy">
                <span class="empty-icon">
                  <Route :size="24" />
                </span>
                <div>
                  <h3>{{ loading ? '正在生成可读行程' : '生成后按 Day 展示完整行程' }}</h3>
                  <p>{{ itineraryNotice }}</p>
                </div>
              </div>
              <div class="skeleton-timeline" aria-hidden="true">
                <div v-for="line in 3" :key="line" class="skeleton-day">
                  <i></i>
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
            </div>

            <div v-else class="itinerary-list">
              <article v-for="day in itineraryDays" :key="day.day" class="day-card">
                <header class="day-header">
                  <div class="day-title-group">
                    <span class="day-index">Day {{ day.day }}</span>
                    <div>
                      <h3>{{ day.title }}</h3>
                      <p>{{ day.dateLabel }} · {{ day.weather }}</p>
                    </div>
                  </div>
                  <div class="day-summary">
                    <span>
                      <Wallet :size="15" />
                      预算 ¥{{ day.budget }}
                    </span>
                    <span>
                      <component :is="day.icon" :size="15" />
                      {{ day.stars }}
                    </span>
                  </div>
                </header>

                <div class="activity-timeline">
                  <div
                    v-for="activity in day.activities"
                    :key="`${day.day}-${activity.period}-${activity.title}-${activity.location}`"
                    class="activity-item"
                  >
                    <div class="activity-time">
                      <strong>{{ activity.period }}</strong>
                      <span>{{ activity.timeRange }}</span>
                    </div>
                    <div class="activity-node" aria-hidden="true"></div>
                    <div class="activity-copy">
                      <img class="activity-thumb" :src="activity.image" :alt="activity.title" />
                      <div class="activity-title-line">
                        <h4>{{ activity.title }}</h4>
                        <span class="cost-pill">¥{{ activity.cost }}</span>
                      </div>
                      <p>{{ activity.detail }}</p>
                      <div class="activity-meta">
                        <span>
                          <MapPin :size="14" />
                          {{ activity.location }}
                        </span>
                        <span>
                          <Navigation :size="14" />
                          {{ activity.transport }}
                        </span>
                      </div>
                      <div v-if="activity.tags.length" class="activity-tags">
                        <span v-for="tag in activity.tags" :key="tag">{{ tag }}</span>
                      </div>
                    </div>
                  </div>
                </div>

                <section v-if="day.routeStops.length" class="route-map-card" aria-label="路线地图预览">
                  <div class="route-map-head">
                    <span>
                      <Map :size="15" />
                      路线预览
                    </span>
                    <small>{{ day.routeSummary }}</small>
                  </div>
                  <div class="route-map-canvas">
                    <svg class="route-map-svg" viewBox="0 0 100 48" preserveAspectRatio="none" aria-hidden="true">
                      <polyline :points="day.routePath" />
                    </svg>
                    <div
                      v-for="stop in day.routeStops"
                      :key="`${day.day}-${stop.index}-${stop.label}`"
                      class="route-stop"
                      :style="{ left: `${stop.x}%`, top: `${stop.y}%` }"
                    >
                      <i>{{ stop.index }}</i>
                      <span>{{ stop.label }}</span>
                      <small>{{ stop.time }}</small>
                    </div>
                  </div>
                </section>

                <footer class="day-notes">
                  <p>
                    <Navigation :size="15" />
                    <span>交通建议</span>
                    {{ day.transportTip }}
                  </p>
                  <p>
                    <ShieldCheck :size="15" />
                    <span>注意事项</span>
                    {{ day.note }}
                  </p>
                </footer>
              </article>
            </div>
          </article>
        </section>

        <aside class="assist-sidebar" aria-label="辅助信息">
          <section class="ai-side-card">
            <div class="ai-card-copy">
              <span>{{ themeProfile.assistantName }}</span>
              <strong>{{ loading ? '正在编排路线' : activeRecordId ? '行程已优化完成' : '随时准备生成' }}</strong>
              <p>{{ structuredResult?.transportSummary || '根据天气、交通、预算和偏好实时校准每日行程。' }}</p>
            </div>
            <img :src="themeProfile.assistantImage" alt="AI 旅程助手" />
            <button type="button" @click="generatePlan" :disabled="loading">
              <MessageSquare :size="16" />
              {{ loading ? '生成中' : themeProfile.assistantCta }}
            </button>
          </section>

          <section class="live-status-card">
            <div class="side-section-title">
              <strong>实时状态</strong>
              <span>{{ planStatusLabel }}</span>
            </div>
            <div class="status-grid">
              <div>
                <CloudRain :size="18" />
                <strong>天气预报</strong>
                <span>{{ structuredResult?.weatherSummary || '小雨转晴 · 22°' }}</span>
              </div>
              <div>
                <Navigation :size="18" />
                <strong>交通提示</strong>
                <span>{{ structuredResult?.transportSummary || `${transportMode}优先，减少折返` }}</span>
              </div>
              <div>
                <Users :size="18" />
                <strong>人流指数</strong>
                <span>适中 · 热门点错峰</span>
              </div>
              <div>
                <ShieldCheck :size="18" />
                <strong>备选方案</strong>
                <span>{{ partialToolFailure ? '工具降级保护' : '雨天备选已准备' }}</span>
              </div>
            </div>
          </section>

          <details class="assist-card">
            <summary>
              <span>
                <Bot :size="16" />
                Agent Trace
              </span>
              <small>{{ agentProgress }}%</small>
            </summary>
            <div class="trace-progress">
              <span :style="{ width: `${agentProgress}%` }"></span>
            </div>
            <div class="trace-list">
              <div
                v-for="step in traceSteps"
                :key="step.label"
                class="trace-step"
                :class="step.state"
              >
                <span class="step-index">{{ step.index }}</span>
                <div class="step-body">
                  <div class="step-line">
                    <strong>{{ step.label }}</strong>
                    <span>{{ stepText(step.state) }}</span>
                  </div>
                  <p v-if="step.detail">{{ step.detail }}</p>
                </div>
              </div>
            </div>
          </details>

          <details class="assist-card">
            <summary>
              <span>
                <Store :size="16" />
                Tool Console
              </span>
              <small>{{ tools.length }}</small>
            </summary>
            <div class="tool-grid">
              <div v-for="tool in tools" :key="tool.name" class="tool-card" :class="tool.state">
                <div class="tool-icon">
                  <component :is="tool.icon" :size="20" />
                </div>
                <div class="tool-body">
                  <div class="tool-title">
                    <strong>{{ tool.name }}</strong>
                    <span><i :class="tool.state"></i>{{ tool.status }}</span>
                  </div>
                  <p>{{ tool.summary }}</p>
                  <small>更新：{{ tool.time }}</small>
                </div>
              </div>
            </div>
          </details>

          <details class="assist-card">
            <summary>
              <span>
                <MessageSquare :size="16" />
                Copilot
              </span>
              <small>辅助</small>
            </summary>
            <div class="assistant-card">
              <div class="assistant-visual">
                <img :src="themeProfile.assistantImage" alt="AI 旅程助手" />
              </div>
              <div class="assistant-head">
                <div>
                  <strong>{{ structuredResult?.title || '等待生成旅行计划' }}</strong>
                  <span>原始响应和追问入口</span>
                </div>
                <button type="button" @click="clearResult" :disabled="loading || !result" aria-label="清空结果">
                  <X :size="16" />
                </button>
              </div>

              <div class="quick-list">
                <button v-for="question in quickQuestions" :key="question" type="button">
                  <MessageSquare :size="15" />
                  <span>{{ question }}</span>
                </button>
              </div>

              <div class="live-answer" :class="{ empty: !result && !loading && !error }">
                <p v-if="loading">正在接收 AI 生成内容...</p>
                <p v-if="partialToolFailure" class="warning-text">部分工具失败，系统已使用保守假设继续生成。</p>
                <p v-if="error" class="error-text">{{ error }}</p>
                <pre v-else-if="result">{{ result }}</pre>
                <p v-else-if="!loading">结构化行程会优先显示在中间，这里仅保留原始文本。</p>
              </div>

              <div class="chat-input">
                <input placeholder="继续追问这次行程..." />
                <button type="button" aria-label="发送">
                  <SendHorizontal :size="17" />
                </button>
              </div>
            </div>
          </details>

          <footer class="feature-dock">
            <button
              v-for="feature in futureFeatures"
              :key="feature.label"
              type="button"
              :class="{ active: feature.active }"
              @click="handleFeatureClick(feature)"
            >
              <component :is="feature.icon" :size="16" />
              <span>{{ feature.label }}</span>
            </button>
          </footer>
        </aside>
      </section>
    </section>

    <div v-if="historyOpen" class="history-layer" @click.self="historyOpen = false">
      <aside class="history-drawer" aria-label="历史记录">
        <header class="history-head">
          <div>
            <span class="section-kicker">Memory Vault</span>
            <strong>历史记录</strong>
            <span>已生成的旅行计划</span>
          </div>
          <button type="button" @click="historyOpen = false" aria-label="关闭历史记录">
            <X :size="18" />
          </button>
        </header>

        <div class="history-body">
          <div v-if="historyLoading" class="history-state">
            <LoaderCircle :size="24" class="spin" />
            <p>正在加载历史记录...</p>
          </div>

          <div v-else-if="historyError" class="history-state">
            <p class="error-text">{{ historyError }}</p>
            <button type="button" class="history-retry" @click="fetchHistoryPlans">重试</button>
          </div>

          <div v-else-if="historyItems.length === 0" class="history-state">
            <History :size="28" />
            <p>暂无历史旅行计划</p>
          </div>

          <div v-else class="history-list">
            <button
              v-for="item in historyItems"
              :key="item.id"
              type="button"
              class="history-item"
              :class="{ selected: selectedHistoryId === item.id }"
              :disabled="historyDetailLoadingId === item.id"
              @click="loadHistoryDetail(item)"
            >
              <div class="history-item-main">
                <strong>{{ item.destination || '未命名目的地' }}</strong>
                <span>{{ item.departureCity || '出发地' }} · {{ item.days || 1 }} 天 · {{ item.budget || '预算未填写' }}</span>
                <p>{{ item.contentPreview || '暂无内容预览' }}</p>
              </div>
              <div class="history-item-meta">
                <LoaderCircle
                  v-if="historyDetailLoadingId === item.id"
                  :size="16"
                  class="spin"
                />
                <span v-else>{{ formatStatus(item.status) }}</span>
                <small>{{ formatHistoryDate(item.createdAt) }}</small>
              </div>
            </button>
          </div>
        </div>
      </aside>
    </div>
  </main>
</template>

<script setup>
import { computed, defineComponent, h, onBeforeUnmount, reactive, ref, watch } from 'vue'
import {
  BookOpen,
  Bot,
  Boxes,
  Calculator,
  CalendarDays,
  CarFront,
  ChevronDown,
  CloudRain,
  CloudSun,
  Compass,
  Database,
  FileText,
  Heart,
  History,
  Home,
  Image as ImageIcon,
  Link2,
  LoaderCircle,
  Map,
  MapPin,
  MessageSquare,
  Navigation,
  Plane,
  PlusCircle,
  RefreshCw,
  Route,
  SendHorizontal,
  Settings,
  ShieldCheck,
  Sparkles,
  Star,
  Store,
  Sun,
  TrainFront,
  Users,
  Wallet,
  X
} from 'lucide-vue-next'

const FieldRow = defineComponent({
  props: {
    label: { type: String, required: true },
    icon: { type: [Object, Function], required: true }
  },
  setup(props, { slots }) {
    return () =>
      h('label', { class: 'field-row' }, [
        h('span', { class: 'field-label' }, [
          h(props.icon, { size: 17 }),
          h('span', props.label)
        ]),
        slots.default?.()
      ])
  }
})

const modes = [
  { key: 'atlas', label: 'Atlas 明亮' },
  { key: 'dark', label: 'Voyage 暗黑' },
  { key: 'beast', label: 'BEAST 作战' }
]

const THEME_STORAGE_KEY = 'atlas-travel-agent-theme'
const travelAsset = (filename) => new URL(`./assets/travel/${filename}`, import.meta.url).href

const viewMode = ref(readSavedTheme())

const travelImages = {
  atlasHero: travelAsset('atlas-hero.jpg'),
  voyageHero: travelAsset('voyage-hero.jpg'),
  beastHero: travelAsset('beast-hero.jpg'),
  skyline: travelAsset('skyline.jpg'),
  hotpot: travelAsset('hotpot.jpg'),
  cable: travelAsset('cable.jpg'),
  train: travelAsset('train.jpg'),
  city: travelAsset('city.jpg'),
  nature: travelAsset('nature.jpg'),
  museum: travelAsset('museum.jpg'),
  nightMarket: travelAsset('night-market.jpg'),
  assistantAtlas: travelAsset('assistant-atlas.jpg'),
  assistantVoyage: travelAsset('assistant-voyage.jpg'),
  assistantBeast: travelAsset('assistant-beast.jpg')
}

const presetImageMap = {
  重庆: travelImages.cable,
  西安: travelImages.city,
  贵阳: travelImages.nature,
  昆明: travelImages.nature,
  长沙: travelImages.hotpot,
  乐山峨眉: travelImages.nature,
  川西小环线: travelImages.nature
}

const activityImageRules = [
  { keywords: ['长江索道', '索道', '缆车', '过江', '江景', '长江'], image: travelImages.cable, priority: 8 },
  { keywords: ['高铁', '动车', '车站', '机场', '出发', '抵达', '交通枢纽'], image: travelImages.train, priority: 8 },
  { keywords: ['火锅', '小吃', '美食', '餐', '吃', '夜市', '八一', '好吃街', '坡子街', '回民街'], image: travelImages.hotpot, priority: 7 },
  { keywords: ['博物馆', '展馆', '历史', '文物', '城墙', '钟楼', '碑林', '兵马俑'], image: travelImages.museum, priority: 7 },
  { keywords: ['洪崖洞', '解放碑', '观景', '夜景', '步行街', '城市', '老街', '街区', '太古里', 'IFS'], image: travelImages.skyline, priority: 6 },
  { keywords: ['市集', '街市', '夜生活', '酒吧', '夜游', '烟火'], image: travelImages.nightMarket, priority: 6 },
  { keywords: ['峨眉', '乐山', '山', '湖', '自然', '草甸', '雪山', '滇池', '公园', '徒步'], image: travelImages.nature, priority: 5 }
]

const locationImageRules = [
  { patterns: ['重庆北站', '重庆西站', '成都东站', '成都东', '高铁站', '机场'], image: travelImages.train },
  { patterns: ['长江索道', '索道', '缆车'], image: travelImages.cable },
  { patterns: ['洪崖洞', '解放碑', '来福士', '千厮门', '观音桥', '老街', '步行街', '城市博物馆'], image: travelImages.skyline },
  { patterns: ['火锅', '好吃街', '八一', '坡子街', '回民街', '夜市', '小吃'], image: travelImages.hotpot },
  { patterns: ['博物馆', '碑林', '钟楼', '城墙', '兵马俑', '展馆'], image: travelImages.museum },
  { patterns: ['酒吧', '市集', '夜生活', '夜游'], image: travelImages.nightMarket },
  { patterns: ['峨眉', '乐山', '滇池', '雪山', '草甸', '公园', '山'], image: travelImages.nature }
]

watch(viewMode, (mode) => {
  try {
    window.localStorage.setItem(THEME_STORAGE_KEY, mode)
  } catch {
    // 浏览器禁用本地存储时保持默认主题即可。
  }
})

const themeProfiles = {
  atlas: {
    brand: '行境 Atlas',
    subtitle: 'AI 智能旅行规划',
    eyebrow: 'Atlas Travel · 真实可读的行程工作台',
    heroLead: '为您量身定制的山城风味之旅',
    planCode: 'AI 规划',
    primaryAction: '保存行程',
    runningLabel: '规划中',
    assistantName: 'AI 行程助手',
    assistantCta: '调整行程',
    runtimeTitle: 'Atlas Runtime',
    avatar: 'A',
    user: 'Atlas Traveler',
    temperature: '26°',
    weatherLine: '晴 18-26°C · 适合步行',
    heroImage: travelImages.atlasHero,
    heroAlt: '浅色山城旅行背景',
    assistantImage: travelImages.assistantAtlas,
    systemImage: travelImages.cable
  },
  dark: {
    brand: '夜巡 Voyage OS',
    subtitle: 'AI Travel Command',
    eyebrow: 'Voyage OS · 私享旅程生成中枢',
    heroLead: '山城秘境、美食江湖、立体魔幻之城',
    planCode: 'Draft',
    primaryAction: '重新规划',
    runningLabel: '规划中',
    assistantName: 'AI 旅程助手',
    assistantCta: '向 AI 咨询行程',
    runtimeTitle: 'Agent Runtime',
    avatar: 'N',
    user: 'NightWalker',
    temperature: '22°',
    weatherLine: '小雨转晴 · 空气优 28',
    heroImage: travelImages.voyageHero,
    heroAlt: '重庆夜景',
    assistantImage: travelImages.assistantVoyage,
    systemImage: travelImages.train
  },
  beast: {
    brand: '野途 BEAST',
    subtitle: 'AI 行程作战引擎',
    eyebrow: 'BEAST AI · 作战级行程优化系统',
    heroLead: '高铁优先、轻装出行、城市突击路线',
    planCode: '#CQ-2D-001',
    primaryAction: '重新规划',
    runningLabel: '作战生成中',
    assistantName: 'BEAST AI 助手',
    assistantCta: '请求战术建议',
    runtimeTitle: 'BEAST Runtime',
    avatar: 'B',
    user: '野途玩家',
    temperature: '28°',
    weatherLine: '多云 · 适合出街',
    heroImage: travelImages.beastHero,
    heroAlt: '城市夜景作战背景',
    assistantImage: travelImages.assistantBeast,
    systemImage: travelImages.train
  }
}

const themeProfile = computed(() => themeProfiles[viewMode.value] || themeProfiles.atlas)

const form = reactive({
  departureCity: '成都',
  destination: '重庆',
  days: 2,
  budget: '1500 元以内',
  companions: '朋友',
  interests: '美食、城市漫步、拍照、夜生活',
  travelStyle: '轻松不赶路'
})

const result = ref('')
const loading = ref(false)
const error = ref('')
const historyOpen = ref(false)
const historyLoading = ref(false)
const historyError = ref('')
const historyItems = ref([])
const historyDetailLoadingId = ref(null)
const selectedHistoryId = ref(null)
const activeRecordId = ref(null)
const structuredResult = ref(null)
const agentTraceItems = ref([])
const toolCallItems = ref([])
const streamStatus = ref('')
const exportLoading = ref(false)
const transportMode = ref('高铁')
const lodgingTags = reactive(['市中心', '性价比'])
const specialTags = reactive(['适合拍照', '雨天备选'])
let currentAbortController = null
let generationSequence = 0

const dayOptions = Array.from({ length: 8 }, (_, index) => index + 1)
const destinationPresets = [
  {
    destination: '重庆',
    days: 2,
    budget: '1500 元以内',
    transport: '高铁',
    summary: '1.5 小时山城周末线',
    image: presetImageMap.重庆,
    interests: '美食、城市漫步、拍照、夜生活',
    lodging: ['市中心', '性价比'],
    special: ['少走路', '适合拍照']
  },
  {
    destination: '西安',
    days: 3,
    budget: '3000 元以内',
    transport: '高铁',
    summary: '历史街区和夜市线',
    image: presetImageMap.西安,
    interests: '美食、博物馆、城市漫步、拍照',
    lodging: ['市中心', '安静'],
    special: ['避开排队', '适合拍照']
  },
  {
    destination: '贵阳',
    days: 3,
    budget: '3000 元以内',
    transport: '高铁',
    summary: '酸汤美食和避暑线',
    image: presetImageMap.贵阳,
    interests: '美食、自然景观、城市漫步、拍照',
    lodging: ['市中心', '性价比'],
    special: ['少走路', '周末适宜']
  },
  {
    destination: '昆明',
    days: 4,
    budget: '3000 元以内',
    transport: '飞机',
    summary: '滇池花市慢旅行',
    image: presetImageMap.昆明,
    interests: '自然景观、拍照、美食、城市漫步',
    lodging: ['市中心', '安静'],
    special: ['雨天备选', '适合拍照']
  },
  {
    destination: '长沙',
    days: 3,
    budget: '3000 元以内',
    transport: '高铁',
    summary: '夜市小吃和博物馆线',
    image: presetImageMap.长沙,
    interests: '美食、夜生活、博物馆、拍照',
    lodging: ['市中心', '性价比'],
    special: ['避开排队', '周末适宜']
  },
  {
    destination: '乐山峨眉',
    days: 2,
    budget: '1500 元以内',
    transport: '高铁',
    summary: '近郊山水和小吃线',
    image: presetImageMap.乐山峨眉,
    interests: '美食、自然景观、拍照、城市漫步',
    lodging: ['安静', '性价比'],
    special: ['少走路', '雨天备选']
  },
  {
    destination: '川西小环线',
    days: 4,
    budget: '5000 元以内',
    transport: '自驾',
    summary: '雪山草甸自驾线',
    image: presetImageMap.川西小环线,
    interests: '自然景观、拍照、城市漫步、美食',
    lodging: ['安静', '设计感酒店'],
    special: ['雨天备选', '周末适宜']
  }
]
const interestOptions = ['美食', '城市漫步', '拍照', '博物馆', '自然景观', '夜生活']
const lodgingOptions = ['市中心', '安静', '性价比', '设计感酒店']
const specialOptions = ['少走路', '适合拍照', '避开排队', '雨天备选', '周末适宜']

const navGroups = [
  {
    title: '工作台',
    items: [
      { label: '新建规划', icon: PlusCircle, active: true, badge: 'AI' },
      { label: '历史记录', icon: History },
      { label: '收藏', icon: Star }
    ]
  },
  {
    title: '能力中心',
    items: [
      { label: '工具市场', icon: Store },
      { label: '知识库', icon: Database },
      { label: '设置', icon: Settings }
    ]
  }
]

const transportOptions = [
  { label: '飞机', icon: Plane },
  { label: '高铁', icon: TrainFront },
  { label: '自驾', icon: CarFront }
]

const tools = computed(() => {
  if (toolCallItems.value.length > 0) {
    return toolCallItems.value.map((tool) => ({
      name: toolDisplayName(tool.toolName),
      icon: toolIcon(tool.toolName),
      status: toolStatusText(tool.status),
      state: stateClass(tool.status),
      summary: toolSummary(tool),
      time: formatToolTime(tool.completedAt || tool.startedAt)
    }))
  }

  return [
    { name: '天气工具', icon: CloudSun, status: '等待中', state: 'waiting', summary: '等待后端 Agent 调用天气工具', time: '--' },
    { name: '景点工具', icon: MapPin, status: '等待中', state: 'waiting', summary: '等待后端 Agent 搜索 POI 候选', time: '--' },
    { name: '交通工具', icon: Navigation, status: '等待中', state: 'waiting', summary: '等待后端 Agent 规划交通建议', time: '--' },
    { name: '预算工具', icon: Calculator, status: '等待中', state: 'waiting', summary: '等待后端 Agent 估算预算', time: '--' },
    { name: 'RAG 知识库', icon: Database, status: '等待中', state: 'waiting', summary: '等待检索本地旅行知识片段', time: '--' }
  ]
})

const partialToolFailure = computed(() =>
  toolCallItems.value.some((tool) => String(tool.status || '').toUpperCase() === 'FAILED')
)

const quickQuestions = computed(() => [
  `从${form.departureCity || '出发地'}怎么去最省心`,
  `把 Day 2 改成更适合拍照`,
  `预算压到 ${form.budget === '800 元以内' ? '600' : '1200'} 元`
])

const futureFeatures = [
  { label: '历史记录', icon: History },
  { label: '行程版本对比', icon: FileText },
  { label: '天气备选方案', icon: CloudRain },
  { label: '地图路线预览', icon: Map },
  { label: '预算拆分', icon: Calculator },
  { label: '景点可信度评分', icon: Star },
  { label: '导出分享', icon: Link2 },
  { label: '多 Agent 协作', icon: Bot, active: true },
  { label: 'RAG 个性化偏好', icon: Database },
  { label: 'MCP 工具市场', icon: Boxes }
]

const TRAVEL_PLANS_API = (import.meta.env.VITE_TRAVEL_PLANS_API || 'http://localhost:39217/api/travel-plans').replace(/\/$/, '')
const apiBaseLabel = computed(() => TRAVEL_PLANS_API)

const selectedInterests = computed(() =>
  form.interests
    .split('、')
    .map((item) => item.trim())
    .filter(Boolean)
)

const tripTitle = computed(() => `${form.destination || '目的地'} ${form.days || 1} 日${form.travelStyle}旅行计划`)
const heroTitle = computed(() => `${form.destination || '目的地'} ${form.days || 1} 日私享旅程`)

const heroChips = computed(() => [
  `为 ${form.companions || '旅客'} 定制`,
  `${transportMode.value}出行`,
  form.travelStyle || '舒适体验',
  selectedInterests.value[0] ? `${selectedInterests.value[0]}主题` : '城市探索'
])

const routeSubtitle = computed(
  () => `${form.departureCity || '出发地'}出发 · ${transportMode.value}优先 · ${form.companions}同行 · 预算 ${form.budget}`
)

const planStatusLabel = computed(() => {
  if (loading.value) return 'Agent 编排中'
  if (error.value) return '生成失败'
  if (streamStatus.value) return formatStatus(streamStatus.value)
  if (activeRecordId.value) return '已生成'
  return '草稿待生成'
})

const planStatusClass = computed(() => {
  if (error.value) return 'failed'
  if (loading.value) return 'active'
  if (activeRecordId.value || structuredResult.value) return 'done'
  return 'waiting'
})

const exportStateLabel = computed(() => {
  if (exportLoading.value) return '正在导出'
  if (activeRecordId.value) return '可导出'
  return '等待记录'
})

const agentProgress = computed(() => {
  const total = traceSteps.value.length || 1
  const done = traceSteps.value.filter((step) => step.state === 'done').length
  if (loading.value) return Math.max(18, Math.round((done / total) * 100))
  if (result.value || structuredResult.value) return 100
  return 0
})

const routeMetrics = computed(() => [
  {
    label: '路线',
    value: `${form.departureCity || '出发地'} → ${form.destination || '目的地'}`,
    hint: `${transportMode.value}优先`,
    image: travelImages.train
  },
  {
    label: '天数',
    value: itineraryDays.value.length ? `${itineraryDays.value.length} 天` : `${form.days || 1} 天`,
    hint: itineraryDays.value.length ? '已收到结构化行程' : '按输入等待生成',
    image: travelImages.cable
  },
  {
    label: '预算',
    value: structuredResult.value?.budgetText || form.budget,
    hint: `${form.companions}同行 · ${form.travelStyle}`,
    image: travelImages.hotpot
  },
  {
    label: '状态',
    value: planStatusLabel.value,
    hint: activeRecordId.value ? '支持导出 Markdown / JSON' : '生成后保存到历史',
    image: travelImages.skyline
  }
])

const itineraryNotice = computed(() => {
  if (structuredResult.value?.dailyPlans?.length) return ''
  if (loading.value) return '正在等待后端返回结构化行程，当前仅展示 Agent 执行状态和原始流式文本。'
  if (error.value) return '本次生成失败，未收到可展示的结构化行程。'
  if (result.value) return '后端未返回结构化行程 JSON，请查看右侧原始文本或重新生成。'
  return '尚未收到后端结构化行程；生成完成后这里会展示真实结果。'
})

const traceSteps = computed(() => {
  if (agentTraceItems.value.length > 0) {
    return agentTraceItems.value.map((step, index) => ({
      index: index + 1,
      label: step.title || step.stepKey || `步骤 ${index + 1}`,
      state: stateClass(step.status),
      detail: step.message || ''
    }))
  }

  return [
    { index: 1, label: '参数校验', state: loading.value ? 'active' : 'waiting', detail: '等待后端创建生成任务' },
    { index: 2, label: '工具调用', state: 'waiting', detail: '天气、POI、交通、预算和 RAG 将由后端执行' },
    { index: 3, label: '生成旅行计划', state: result.value ? 'done' : 'waiting', detail: 'Markdown 与结构化 JSON 会分别返回' }
  ]
})

const itineraryDays = computed(() => {
  if (structuredResult.value?.dailyPlans?.length) {
    return structuredResult.value.dailyPlans.map((day) => normalizeStructuredDay(day))
  }
  return []
})

function applyDestinationPreset(preset) {
  form.departureCity = '成都'
  form.destination = preset.destination
  form.days = preset.days
  form.budget = preset.budget
  form.interests = preset.interests
  form.travelStyle = '轻松不赶路'
  transportMode.value = preset.transport
  replaceTagList(lodgingTags, preset.lodging)
  replaceTagList(specialTags, preset.special)
}

function replaceTagList(target, next) {
  target.splice(0, target.length, ...next)
}

function normalizeStructuredDay(day) {
  const allActivities = [
    ...(day.morningActivities || []).map((activity) => mapStructuredActivity(activity, '上午')),
    ...(day.afternoonActivities || []).map((activity) => mapStructuredActivity(activity, '下午')),
    ...(day.eveningActivities || []).map((activity) => mapStructuredActivity(activity, '晚上'))
  ]
  const routePreview = buildRoutePreview(allActivities)
  const weatherText = structuredResult.value?.weatherSummary || day.notes?.[0] || '天气待确认'
  const dayNumber = day.dayNumber || 1
  return {
    day: dayNumber,
    dateLabel: day.dateLabel || `第 ${dayNumber} 天`,
    title: day.title || day.theme || `第 ${dayNumber} 天`,
    weather: compactText(weatherText, 28),
    icon: weatherText.includes('雨') ? CloudRain : weatherText.includes('晴') ? Sun : CloudSun,
    budget: Number(day.estimatedCost || 0),
    transportTip: compactText(day.transportTips?.[0] || structuredResult.value?.transportSummary || '按后端交通建议执行', 80),
    note: compactText(day.notes?.[0] || structuredResult.value?.riskWarnings?.[0] || '预留弹性时间，现场排队时优先调整低优先级活动', 80),
    walk: Math.max(1, Math.min(5, Math.ceil(allActivities.length / 2))),
    stars: allActivities.some((activity) => activity.weatherSensitive) ? '★★★★☆' : '★★★★★',
    routeStops: routePreview.stops,
    routePath: routePreview.path,
    routeSummary: routePreview.summary,
    activities: allActivities
  }
}

function mapStructuredActivity(activity, period) {
  const tags = activity.tags || []
  const location = activity.location || activity.name || '地点待确认'
  const image = resolveActivityImage(activity)
  const fallbackTransport = period === '上午'
    ? '从住宿地出发，优先公共交通或打车'
    : '按同片区顺路移动，减少折返'
  return {
    period,
    timeRange: activity.timeRange || '时间待确认',
    title: activity.name || '待定活动',
    detail: activity.description || activity.reason || activity.location || '后端结构化结果',
    location,
    image,
    transport: activity.transportTip || activity.transport || activity.routeTip || fallbackTransport,
    cost: Number(activity.estimatedCost || 0),
    tags: tags.slice(0, 3),
    weatherSensitive: Boolean(activity.weatherSensitive)
  }
}

function resolveActivityImage(activity) {
  const text = normalizeMatchText([
    activity?.name,
    activity?.description,
    activity?.location,
    activity?.reason,
    ...(activity?.tags || [])
  ].join(' '))

  const locationMatch = locationImageRules.find((rule) =>
    rule.patterns.some((pattern) => text.includes(normalizeMatchText(pattern)))
  )
  if (locationMatch) return locationMatch.image

  const scoredMatch = activityImageRules
    .map((rule) => ({
      image: rule.image,
      score: rule.keywords.reduce(
        (total, keyword) => total + (text.includes(normalizeMatchText(keyword)) ? rule.priority || 1 : 0),
        0
      )
    }))
    .filter((rule) => rule.score > 0)
    .sort((left, right) => right.score - left.score)[0]

  return scoredMatch?.image || travelImages.skyline
}

function normalizeMatchText(value) {
  return String(value || '').toLowerCase().replace(/\s+/g, '')
}

function readSavedTheme() {
  try {
    const saved = window.localStorage.getItem(THEME_STORAGE_KEY)
    return modes.some((mode) => mode.key === saved) ? saved : 'atlas'
  } catch {
    return 'atlas'
  }
}

function buildRoutePreview(activities) {
  const stops = activities
    .filter((activity) => activity?.location || activity?.title)
    .slice(0, 5)
    .map((activity, index, list) => {
      const denominator = Math.max(1, list.length - 1)
      const x = 8 + (index / denominator) * 84
      const yPattern = [64, 34, 54, 24, 44]
      return {
        index: index + 1,
        x: Math.round(x),
        y: yPattern[index] || 48,
        label: compactText(activity.location || activity.title, 12),
        time: compactText(activity.timeRange || activity.period, 12)
      }
    })

  return {
    stops,
    path: stops.map((stop) => `${stop.x},${stop.y}`).join(' '),
    summary: stops.length > 1
      ? `${stops[0].label} → ${stops[stops.length - 1].label}`
      : stops[0]?.label || '等待路线'
  }
}

function toggleInterest(tag) {
  const current = selectedInterests.value
  const next = current.includes(tag) ? current.filter((item) => item !== tag) : [...current, tag]
  form.interests = next.join('、')
}

function toggleTag(list, tag) {
  const index = list.indexOf(tag)
  if (index >= 0) {
    list.splice(index, 1)
  } else {
    list.push(tag)
  }
}

function stepText(state) {
  if (state === 'done') return '已完成'
  if (state === 'active') return '进行中'
  if (state === 'failed') return '失败'
  return '等待中'
}

function stateClass(status) {
  const normalized = String(status || '').toUpperCase()
  if (['COMPLETED', 'DONE', 'SUCCESS'].includes(normalized)) return 'done'
  if (['RUNNING', 'GENERATING', 'ACTIVE'].includes(normalized)) return 'active'
  if (['FAILED', 'ERROR'].includes(normalized)) return 'failed'
  return 'waiting'
}

function toolDisplayName(name) {
  const normalized = String(name || '')
  if (normalized.includes('Weather')) return '天气工具'
  if (normalized.includes('Poi')) return '景点 POI 工具'
  if (normalized.includes('Transport')) return '交通路线工具'
  if (normalized.includes('Budget')) return '预算估算工具'
  if (normalized.includes('Knowledge')) return 'RAG 知识库'
  return normalized || '工具调用'
}

function toolIcon(name) {
  const normalized = String(name || '')
  if (normalized.includes('Weather')) return CloudSun
  if (normalized.includes('Poi')) return MapPin
  if (normalized.includes('Transport')) return Navigation
  if (normalized.includes('Budget')) return Calculator
  if (normalized.includes('Knowledge')) return Database
  return BookOpen
}

function toolStatusText(status) {
  const normalized = String(status || '').toUpperCase()
  if (normalized === 'COMPLETED') return '已完成'
  if (normalized === 'RUNNING') return '进行中'
  if (normalized === 'FAILED') return '失败'
  return '等待中'
}

function toolSummary(tool) {
  if (tool.errorMessage) return `调用失败：${tool.errorMessage}`
  const output = parseJsonLoose(tool.outputJson)
  if (!output) return tool.status === 'RUNNING' ? '后端工具正在执行' : '暂无工具输出'
  if (output.summary) return compactText(output.summary, 64)
  if (output.arrivalAdvice) return compactText(output.arrivalAdvice, 64)
  if (output.totalEstimated) return `估算总费用：¥${output.totalEstimated}`
  if (Array.isArray(output.poiCandidates)) return `返回 ${output.poiCandidates.length} 个候选景点`
  if (Array.isArray(output)) return `命中 ${output.length} 条上下文`
  return compactText(JSON.stringify(output), 64)
}

function formatToolTime(value) {
  if (!value) return '--'
  return formatHistoryDate(value)
}

function compactText(value, maxLength = 80) {
  const text = String(value || '').replace(/\s+/g, ' ').trim()
  return text.length <= maxLength ? text : `${text.slice(0, maxLength)}...`
}

function parseJsonLoose(value) {
  if (!value) return null
  if (typeof value === 'object') return value
  try {
    return JSON.parse(value)
  } catch {
    return null
  }
}

function clearResult() {
  resetPlanState()
}

function abortCurrentGeneration() {
  if (currentAbortController) {
    generationSequence += 1
    currentAbortController.abort()
    currentAbortController = null
  }
  loading.value = false
}

function resetPlanState() {
  activeRecordId.value = null
  structuredResult.value = null
  agentTraceItems.value = []
  toolCallItems.value = []
  streamStatus.value = ''
  result.value = ''
  error.value = ''
}

function isCurrentGeneration(controller, generationId) {
  return currentAbortController === controller && generationSequence === generationId
}

function handleNavItem(item) {
  if (item.label === '历史记录') {
    openHistoryPanel()
  }
}

function handleFeatureClick(feature) {
  if (feature.label === '历史记录') {
    openHistoryPanel()
  }
}

function openHistoryPanel() {
  historyOpen.value = true
  if (!historyLoading.value) {
    fetchHistoryPlans()
  }
}

async function fetchHistoryPlans() {
  historyLoading.value = true
  historyError.value = ''

  try {
    const response = await fetch(TRAVEL_PLANS_API)
    if (!response.ok) {
      throw new Error(`加载失败：${response.status}`)
    }

    const data = await response.json()
    historyItems.value = Array.isArray(data) ? data : data.items || data.data || []
  } catch (err) {
    historyError.value = err instanceof Error ? err.message : '加载历史记录失败'
  } finally {
    historyLoading.value = false
  }
}

async function loadHistoryDetail(item) {
  if (!item?.id) return

  abortCurrentGeneration()
  selectedHistoryId.value = item.id
  historyDetailLoadingId.value = item.id
  error.value = ''

  try {
    const response = await fetch(`${TRAVEL_PLANS_API}/${encodeURIComponent(item.id)}`)
    if (!response.ok) {
      throw new Error(`详情加载失败：${response.status}`)
    }

    const detail = await response.json()
    result.value = detail.content || ''
    structuredResult.value = detail.structuredResult || parseJsonLoose(detail.structuredResultJson)
    agentTraceItems.value = Array.isArray(detail.agentTrace)
      ? detail.agentTrace
      : parseJsonLoose(detail.agentTraceJson) || []
    toolCallItems.value = Array.isArray(detail.toolCalls)
      ? detail.toolCalls
      : parseJsonLoose(detail.toolCallsJson) || []
    activeRecordId.value = detail.id || item.id
    streamStatus.value = detail.status || item.status || ''
    error.value = detail.errorMessage || ''
    form.departureCity = detail.departureCity || item.departureCity || form.departureCity
    form.destination = detail.destination || item.destination || form.destination
    form.days = Number(detail.days || item.days || form.days)
    form.budget = detail.budget || item.budget || form.budget
    form.companions = detail.companions || item.companions || form.companions
    form.interests = detail.interests || item.interests || form.interests
    form.travelStyle = detail.travelStyle || item.travelStyle || form.travelStyle
    historyOpen.value = false
  } catch (err) {
    historyError.value = err instanceof Error ? err.message : '加载历史详情失败'
  } finally {
    historyDetailLoadingId.value = null
  }
}

function formatHistoryDate(value) {
  if (!value) return '时间未知'

  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)

  return new Intl.DateTimeFormat('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).format(date)
}

function formatStatus(status) {
  const statusMap = {
    GENERATING: '生成中',
    COMPLETED: '已完成',
    FAILED: '失败',
    CANCELLED: '已中断'
  }
  return statusMap[status] || status || '未知'
}

async function generatePlan() {
  abortCurrentGeneration()
  const generationId = generationSequence + 1
  generationSequence = generationId
  resetPlanState()
  loading.value = true
  const controller = new AbortController()
  currentAbortController = controller

  try {
    const response = await fetch(`${TRAVEL_PLANS_API}/stream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      signal: controller.signal,
      body: JSON.stringify({
        ...form,
        interests: `${form.interests}；交通方式：${transportMode.value}；住宿偏好：${lodgingTags.join('、')}；特殊要求：${specialTags.join('、')}`
      })
    })

    if (!response.ok || !response.body) {
      throw new Error(`请求失败：${response.status}`)
    }

    await readSseStream(response.body, () => isCurrentGeneration(controller, generationId))
  } catch (err) {
    if (err instanceof DOMException && err.name === 'AbortError') {
      return
    }
    if (isCurrentGeneration(controller, generationId)) {
      error.value = err instanceof Error ? err.message : '生成失败'
    }
  } finally {
    if (isCurrentGeneration(controller, generationId)) {
      currentAbortController = null
      loading.value = false
      if (!historyLoading.value) {
        fetchHistoryPlans()
      }
    }
  }
}

async function readSseStream(body, isActive = () => true) {
  const reader = body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  while (true) {
    const { value, done } = await reader.read()
    if (done) break
    if (!isActive()) break

    buffer += decoder.decode(value, { stream: true })
    const events = buffer.split('\n\n')
    buffer = events.pop() || ''

    for (const event of events) {
      if (!isActive()) break
      appendSseEvent(event)
    }
  }

  if (buffer && isActive()) appendSseEvent(buffer)
}

function appendSseEvent(eventText) {
  const dataLines = eventText
    .split('\n')
    .filter((line) => line.startsWith('data:'))
    .map((line) => line.slice(5).trimStart())

  const data = dataLines.join('\n')
  if (!data || data === '[DONE]') return

  const event = parseJsonLoose(data)
  if (!event?.type) {
    result.value += data
    return
  }

  applyStreamEvent(event)
}

function applyStreamEvent(event) {
  if (event.recordId) activeRecordId.value = event.recordId
  if (event.status) streamStatus.value = event.status

  if (event.agentStep) {
    upsertByKey(agentTraceItems.value, event.agentStep, 'stepKey')
  }

  if (event.toolCall) {
    upsertToolCall(event.toolCall)
  }

  if (event.type === 'LLM_DELTA' && event.delta) {
    result.value += event.delta
  }

  if (event.type === 'STRUCTURED_RESULT_COMPLETED' && event.structuredResult) {
    structuredResult.value = event.structuredResult
  }

  if (event.type === 'PLAN_FAILED') {
    error.value = event.error || '生成失败'
    loading.value = false
  }

  if (event.type === 'PLAN_COMPLETED') {
    loading.value = false
  }

  if (event.type === 'PLAN_CANCELLED') {
    loading.value = false
  }
}

function upsertByKey(list, item, key) {
  const value = item?.[key]
  const index = value ? list.findIndex((current) => current?.[key] === value) : -1
  if (index >= 0) {
    list.splice(index, 1, item)
  } else {
    list.push(item)
  }
}

function upsertToolCall(toolCall) {
  const index = toolCallItems.value.findIndex(
    (current) => current.toolName === toolCall.toolName && current.startedAt === toolCall.startedAt
  )
  if (index >= 0) {
    toolCallItems.value.splice(index, 1, toolCall)
    return
  }

  const runningIndex = toolCallItems.value.findIndex(
    (current) => current.toolName === toolCall.toolName && current.status === 'RUNNING'
  )
  if (runningIndex >= 0) {
    toolCallItems.value.splice(runningIndex, 1, toolCall)
    return
  }

  toolCallItems.value.push(toolCall)
}

async function exportMarkdown() {
  await exportPlan('markdown')
}

async function exportStructuredJson() {
  await exportPlan('json')
}

async function exportPlan(format) {
  if (!activeRecordId.value || exportLoading.value) return

  exportLoading.value = true
  error.value = ''

  try {
    const response = await fetch(
      `${TRAVEL_PLANS_API}/${encodeURIComponent(activeRecordId.value)}/export?format=${encodeURIComponent(format)}`
    )
    if (!response.ok) {
      throw new Error(`导出失败：${response.status}`)
    }

    const blob = await response.blob()
    const filename = filenameFromDisposition(response.headers.get('content-disposition')) || fallbackExportFilename(format)
    downloadBlob(filename, blob)
  } catch (err) {
    error.value = err instanceof Error ? err.message : '导出失败'
  } finally {
    exportLoading.value = false
  }
}

function downloadBlob(filename, blob) {
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}

function filenameFromDisposition(value) {
  if (!value) return ''

  const utf8Match = value.match(/filename\*=UTF-8''([^;]+)/i)
  if (utf8Match?.[1]) return decodeURIComponent(utf8Match[1].replace(/"/g, ''))

  const filenameMatch = value.match(/filename="?([^";]+)"?/i)
  return filenameMatch?.[1] || ''
}

function fallbackExportFilename(format) {
  const extension = format === 'json' ? 'json' : 'md'
  return `travel-plan-${activeRecordId.value}.${extension}`
}

onBeforeUnmount(() => {
  abortCurrentGeneration()
})
</script>
