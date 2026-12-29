<script setup>
import {ref, onMounted, computed} from 'vue'
import {Layers, Smartphone, Laptop, Headphones, Tablet, CodeXml, LogOut, Plus, X, CircleUserRound, ChevronDown, MessageSquareText} from 'lucide-vue-next'
import {request, loggedIn, remember, forget} from './api'
import './style.css'

const icons = {手机:Smartphone,电脑:Laptop,耳机:Headphones,平板:Tablet}
const category = ref('全部'), mine = ref(false), posts = ref([]), state = ref('loading')
const user = ref(null), restoring = ref(true), busy = ref(false)
const dialog = ref(), mode = ref('login'), error = ref(''), notice = ref('')
const username = ref(''), password = ref(''), nickname = ref('')
const title = ref(''), body = ref(''), topic = ref('手机')
const path = computed(() => (mine.value ? 'posts/mine' : 'posts') +
  (category.value === '全部' ? '' : '?category=' + encodeURIComponent(category.value)))
const heading = computed(() => ({login:'登录', register:'注册账号', compose:'发布讨论'})[mode.value])
let serial = 0

function resetIdentity() {
  forget()
  user.value = null
  mine.value = false
  title.value = body.value = nickname.value = username.value = password.value = ''
}

function expire() {
  resetIdentity()
  dialog.value.close()
  notice.value = '登录已失效，请重新登录。'
  return load('全部')
}

async function load(name, personal = mine.value) {
  const id = ++serial
  category.value = name
  mine.value = personal
  state.value = 'loading'
  posts.value = []
  try {
    const result = await request(path.value, null, personal)
    if (id !== serial) return
    posts.value = result
    state.value = 'ready'
  } catch (e) {
    if (id !== serial) return
    if (personal && e.status === 401) return expire()
    state.value = 'error'
  }
}

function open(next) {
  mode.value = next
  error.value = notice.value = password.value = ''
  if (next === 'compose' && category.value !== '全部') topic.value = category.value
  if (!dialog.value.open) dialog.value.showModal()
}

async function submit() {
  if (busy.value) return
  busy.value = true
  error.value = ''
  try {
    if (mode.value === 'compose') {
      await request('posts', {category:topic.value,title:title.value,body:body.value}, true)
      title.value = body.value = ''
      dialog.value.close()
      notice.value = '已发布到' + topic.value + '。'
      await load(topic.value)
    } else {
      const data = {username:username.value,password:password.value}
      if (mode.value === 'register') data.nickname = nickname.value
      const result = await request('auth/' + mode.value, data)
      remember(result.token)
      user.value = result.user
      dialog.value.close()
      notice.value = mode.value === 'register' ? '注册成功，已自动登录。' : '登录成功。'
    }
  } catch (e) {
    if (mode.value === 'compose') {
      if (e.status === 401) return expire()
      error.value = '未能确认发布结果，请刷新核对后再试。'
    } else {
      error.value = ({400:'请检查账号、昵称和密码格式。',401:'账号或密码不正确。',409:'该账号已经注册，请换一个或直接登录。'})[e.status] || '无法连接服务，请稍后重试。'
    }
  } finally { busy.value = false }
}

async function logout() {
  busy.value = true
  try {
    await request('auth/logout', {}, true)
    notice.value = '已退出登录。'
  } catch (e) {
    notice.value = e.status === 401 ? '登录已过期。' : '已清除本页登录信息，未确认服务器退出状态。'
  } finally {
    resetIdentity()
    await load('全部')
    busy.value = false
  }
}

onMounted(async () => {
  load('全部')
  try {
    if (loggedIn()) user.value = await request('auth/me', null, true)
  } catch (e) {
    if (e.status === 401) await expire()
    else notice.value = '暂时无法恢复登录，请刷新页面。'
  } finally { restoring.value = false }
})
</script>

<template>
<header><div class="bar">
  <strong><Layers/>像素里</strong><small>数码社区</small>
  <div class="space"></div>
  <template v-if="user">
    <span class="name">{{user.nickname}}</span>
    <button class="link" :disabled="busy" @click="logout"><LogOut/>退出</button>
  </template>
  <template v-else-if="!restoring">
    <button class="link" @click="open('login')">登录</button>
    <button class="primary" @click="open('register')">注册</button>
  </template>
</div></header>
<main>
<section>
  <div class="row">
    <h1>{{mine?'我的帖子':'最新讨论'}}</h1>
    <button class="primary" :disabled="restoring || busy" @click="open(user?'compose':'login')"><Plus/>发布讨论</button>
  </div>
  <button v-if="user" class="link switch" @click="load('全部',!mine)">{{mine?'← 返回社区':'我的帖子 →'}}</button>
  <nav aria-label="产品分类">
    <button v-for="name in ['全部',...Object.keys(icons)]" :key="name" :aria-pressed="category===name" @click="load(name)">{{name}}</button>
  </nav>
  <p role="status" v-if="notice">{{notice}}</p>
  <div aria-live="polite">
    <p v-if="state==='loading'">正在读取讨论…</p>
    <p v-else-if="state==='error'">无法读取帖子。 <button @click="load(category)">重试</button></p>
    <article v-else-if="!posts.length" class="empty">
      <MessageSquareText/><h2>{{mine?'你在这里还没有发帖':'这个分类暂时没有帖子'}}</h2>
      <button @click="load('全部',false)">查看全部讨论</button>
    </article>
    <article v-else v-for="post in posts" :key="post.id">
      <div class="meta">
        <span class="tag"><component :is="icons[post.category]"/>{{post.category}}</span>
        <span>{{post.author}}</span>
        <b v-if="user && post.authorId===user.id">我</b>
        <small class="number">#{{post.id}}</small>
      </div>
      <h2>{{post.title}}</h2><p>{{post.body}}</p>
    </article>
  </div>
</section>
<aside>
  <div class="card profile">
    <CircleUserRound/>
    <h3>{{user?user.nickname:'欢迎来到像素里'}}</h3>
    <p>{{user?'@'+user.username:'浏览讨论无需账号。登录后可以发布体验、查看自己的帖子。'}}</p>
    <button v-if="!user" class="link" @click="open('register')">创建账号 →</button>
    <p v-else>发帖时会显示你的昵称。</p>
  </div>
  <div class="card guide">
    <h3><CodeXml/> 跟着请求读代码</h3>
    <p>切换分类，观察列表请求的变化。</p>
    <b>01　Vue 发出请求</b><code>GET /api/{{decodeURIComponent(path)}}</code>
    <ChevronDown/><b>02　后端处理</b><code>PostController.{{mine?'mine':'latest'}}()</code>
    <ChevronDown/><b>03　数据库筛选</b><p>{{mine?'当前账号 · ':'所有作者 · '}}{{category}}</p>
    <ChevronDown/><b>04　页面更新</b><p>{{state==='ready'?'收到 '+posts.length+' 条帖子':state==='loading'?'等待响应':'请求失败'}}</p>
    <details v-if="state==='ready'"><summary>查看返回的 JSON</summary><pre>{{JSON.stringify(posts,null,2)}}</pre></details>
  </div>
</aside>
</main>
<dialog ref="dialog" aria-labelledby="dialog-title" @close="password=''" @cancel="busy && $event.preventDefault()">
  <div class="row"><h2 id="dialog-title">{{heading}}</h2><button aria-label="关闭" :disabled="busy" class="link" @click="dialog.close()"><X/></button></div>
  <form @submit.prevent="submit">
    <template v-if="mode==='compose'">
      <label>分类<select v-model="topic"><option v-for="t in Object.keys(icons)" :key="t">{{t}}</option></select></label>
      <label>标题<input v-model.trim="title" maxlength="100" required placeholder="分享一个使用体验"></label>
      <label>正文<textarea v-model.trim="body" maxlength="2000" rows="5" required placeholder="从你最在意的细节说起…"></textarea></label>
    </template>
    <template v-else>
      <label>账号<input v-model.trim="username" autocomplete="username" required pattern="[a-zA-Z0-9_]{3,32}" placeholder="3–32 位字母、数字或下划线"></label>
      <label v-if="mode==='register'">昵称<input v-model.trim="nickname" required maxlength="24" placeholder="公开显示，最多 24 个字符"></label>
      <label>密码<input v-model="password" type="password" :autocomplete="mode==='register'?'new-password':'current-password'" required minlength="8" maxlength="72" placeholder="至少 8 位，最多 72 字节"></label>
      <small>本机学习环境，请使用独立的测试密码。再次登录会使上次登录失效。</small>
    </template>
    <p v-if="error" role="alert">{{error}}</p>
    <button class="primary" :disabled="busy || (mode==='compose' && (!title || !body))">{{busy?'请稍候…':heading}}</button>
    <button v-if="mode!=='compose'" type="button" class="link" :disabled="busy" @click="open(mode==='login'?'register':'login')">{{mode==='login'?'还没有账号？立即注册':'已有账号？登录'}}</button>
  </form>
</dialog>
</template>
