<script setup>
import {ref, onMounted} from 'vue'
import {Layers, Smartphone, Laptop, Headphones, Tablet, ArrowDown, CodeXml} from 'lucide-vue-next'
const icons = {手机:Smartphone,电脑:Laptop,耳机:Headphones,平板:Tablet}
const category = ref('全部')
const posts = ref([])
const state = ref('loading')
const url = ref('')
const title = ref('')
const body = ref('')
const topic = ref('手机')
const busy = ref(false)
const notice = ref('')
const editor = ref()
async function publish() {
  if (busy.value) return
  busy.value = true
  notice.value = ''
  const selected = topic.value
  try {
    const response = await fetch('/api/posts', {
      method:'POST', headers:{'Content-Type':'application/json'},
      body:JSON.stringify({category:selected,title:title.value,body:body.value})
    })
    if (!response.ok) throw Error(response.status)
    title.value = body.value = ''
    editor.value.open = false
    notice.value = '已发布到' + selected + '，可刷新页面核对。'
    await load(selected)
  } catch {
    notice.value = '未确认发布成功，请先刷新核对帖子，再决定是否重试。'
  } finally { busy.value = false }
}
let serial = 0

async function load(name) {
  const requestId = ++serial
  category.value = name
  state.value = 'loading'
  url.value = '/api/posts' + (name === '全部' ? '' : '?category=' + encodeURIComponent(name))
  try {
    const response = await fetch(url.value)
    if (!response.ok) throw Error(response.status)
    const result = await response.json()
    // 快速切换时，只显示最后一次点击对应的结果。
    if (requestId !== serial) return
    posts.value = result
    state.value = 'ready'
  } catch {
    if (requestId === serial) state.value = 'error'
  }
}
onMounted(() => load('全部'))
</script>

<template>
<header><div><Layers/>像素里 <small>数码社区</small><span>本地开发 · 02</span></div></header>
<main>
<section>
<h1>最新讨论</h1>
<details ref="editor" class="editor">
<summary>＋ 发布讨论</summary>
<form @submit.prevent="publish">
<label>分类<select v-model="topic" :disabled="busy"><option v-for="t in Object.keys(icons)" :key="t">{{t}}</option></select></label>
<label>标题<input v-model.trim="title" maxlength="100" required :disabled="busy" placeholder="分享一个使用体验"></label>
<label>正文<textarea v-model.trim="body" maxlength="2000" rows="4" required :disabled="busy"></textarea></label>
<button :disabled="busy || !title || !body">{{busy?'发布中…':'发布到社区'}}</button>
</form>
</details>
<p role="status">{{notice}}</p>
<nav aria-label="产品分类"><button v-for="name in ['全部', ...Object.keys(icons)]" :key="name"
 :aria-pressed="category===name" @click="load(name)">{{name}}</button></nav>
<div aria-live="polite">
<p v-if="state==='loading'">正在读取帖子…</p>
<p v-else-if="state==='error'">未能读取帖子，请检查后端服务。 <button @click="load(category)">重试</button></p>
<p v-else-if="!posts.length">这个分类暂时没有帖子。 <button @click="load('全部')">查看全部</button></p>
<article v-else v-for="post in posts" :key="post.id">
<div class="meta"><component :is="icons[post.category]" :size="17"/> {{post.category}} <i/> {{post.author}}</div>
<h2>{{post.title}}</h2><p>{{post.body}}</p>
</article>
</div>
</section>
<aside>
<h3><CodeXml/> 跟着请求读代码</h3>
<p>切换左侧分类，观察请求地址和返回条数。</p>
<b>01　Vue 发起请求</b><code>GET {{decodeURIComponent(url)}}</code>
<ArrowDown/><b>02　Spring Boot 接收</b><code>PostController.latest()</code>
<ArrowDown/><b>03　查询 posts 数据表</b>
<code>{{category==='全部'?'按发布时间倒序':'筛选分类 · '+category}}</code>
<ArrowDown/><b>04　页面更新</b>
<p>{{state==='ready'?'收到 '+posts.length+' 条帖子':state==='loading'?'等待响应':'请求失败'}}</p>
<details v-if="state==='ready'"><summary>查看返回的 JSON</summary><pre>{{JSON.stringify(posts,null,2)}}</pre></details>
</aside>
</main>
</template>
<style>
*{box-sizing:border-box}body{font-family:"Microsoft YaHei",sans-serif;background:#f5f6f8;color:#162336}
header{background:white;border-bottom:1px solid #e6e9ee}
header div,main{max-width:1080px;margin:auto;padding:0 22px}
header div,h3,.meta,nav{display:flex;align-items:center;gap:10px}
header div{height:72px;font-size:21px;font-weight:800}
svg,.meta,summary{color:#08766b}
small,span{font-size:13px;font-weight:400;color:#596675}span{margin-left:auto}
main{display:grid;grid-template-columns:minmax(0,1fr) 310px;gap:32px;padding-top:36px;padding-bottom:48px}
h1,h3{margin:0 0 20px}h1{font-size:28px}h2{font-size:19px;margin:13px 0 8px}
nav{margin-bottom:20px;flex-wrap:wrap;gap:6px}
button{border:0;padding:9px 16px;border-radius:24px;background:#e8ebef;color:#38485b;cursor:pointer;font:inherit;font-size:14px}
button:hover{background:#d2eae5}button[aria-pressed=true]{background:#077568;color:white}
article,aside{background:white;border:1px solid #e6e9ee;border-radius:16px;padding:22px;margin-bottom:14px}
p,code,pre{font-size:14px;line-height:1.8;color:#536172;margin:0;white-space:pre-wrap;overflow-wrap:anywhere}
.meta,b,summary{font-size:13px}i{background:#a3afbd;width:3px;height:3px;border-radius:50%}
aside{align-self:start;background:#eff9f6;border-color:#d3eae3;min-width:0}aside>svg{display:block;margin:12px 0;width:16px}
aside>p{margin:8px 0 18px}code{display:block;margin-top:6px}summary{cursor:pointer}pre{font-size:12px}
@media(max-width:760px){main{display:block;padding:22px 14px}button{padding:8px 12px}article{padding:16px}}
.editor{margin-bottom:16px;background:white;padding:14px 18px;border-radius:14px}
.editor summary{font-size:15px;font-weight:bold}
form{display:grid;gap:14px;margin-top:18px;font-size:14px}
input,textarea,select{display:block;font:inherit;margin-top:6px;width:100%;border:1px solid #cbd6d6;border-radius:8px;padding:10px;color:inherit}
form button{background:#077568;color:white;justify-self:start}
form button:hover{background:#05554b}
button:disabled{opacity:.5;cursor:default}
p[role=status]:not(:empty){margin-bottom:14px;color:#077568}
article{overflow-wrap:anywhere}
</style>
