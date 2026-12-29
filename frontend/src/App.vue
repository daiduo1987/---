<script setup>
import {ref, onMounted, computed} from 'vue'
import {Layers, CodeXml, LogOut, Plus, X, MessageSquareText, ImagePlus, Heart, Bookmark, ChevronRight, UserRoundPlus} from 'lucide-vue-next'
import {request, loggedIn, remember, forget} from './api'
import PostCard from './PostCard.vue'
import './style.css'
const categories=['全部','手机','电脑','耳机','平板']
const scopes={all:'最新讨论',following:'我的关注',saved:'我的收藏',mine:'我的帖子'}
const category=ref('全部'), scope=ref('all'), posts=ref([]), state=ref('loading')
const user=ref(null), restoring=ref(true), busy=ref(false), more=ref(false)
const dialog=ref(), mode=ref('login'), error=ref(''), notice=ref('')
const username=ref(''), password=ref(''), nickname=ref('')
const title=ref(''), body=ref(''), topic=ref('手机'), photo=ref(null), preview=ref('')
const member=ref(null), detail=ref(null), comments=ref([]), reply=ref(null), comment=ref('')
const path=ref('posts')
const heading=computed(()=>({login:'登录',register:'注册账号',compose:'发布讨论',detail:'讨论详情'})[mode.value])
let serial=0
function clearPhoto(){
  if(preview.value) URL.revokeObjectURL(preview.value)
  preview.value=''
  photo.value=null
}
function choosePhoto(e){
  const file=e.target.files[0]
  if(!file) return
  e.target.value=''
  error.value=''
  if(!['image/jpeg','image/png'].includes(file.type)||file.size>5242880){
    error.value='请选择不超过 5 MB 的 JPG 或 PNG 图片。'
    return
  }
  clearPhoto()
  photo.value=file
  preview.value=URL.createObjectURL(file)
}
function reset(){
  forget()
  user.value=member.value=detail.value=null
  scope.value='all'
  title.value=body.value=nickname.value=username.value=password.value=comment.value=''
  clearPhoto()
}
function expire(){
  reset()
  dialog.value.close()
  notice.value='登录已失效，请重新登录。'
  return load('全部')
}
async function load(name=category.value,append=false){
  const id=++serial
  category.value=name
  state.value=append?'more':'loading'
  if(!append) posts.value=[]
  const params=new URLSearchParams({scope:scope.value,offset:posts.value.length})
  if(name!=='全部') params.set('category',name)
  if(member.value) params.set('author',member.value.id)
  path.value='posts?'+params
  try{
    const result=await request(path.value,null,!!user.value)
    if(id!==serial) return
    posts.value.push(...result)
    more.value=result.length===12
    state.value='ready'
  }catch(e){
    if(id!==serial) return
    if(e.status===401) return expire()
    state.value='error'
  }
}
function open(next){
  mode.value=next
  error.value=notice.value=password.value=''
  if(next==='compose' && category.value!=='全部') topic.value=category.value
  if(!dialog.value.open) dialog.value.showModal()
}
function visit(key){
  if(key!=='all' && !user.value) return open('login')
  member.value=null
  scope.value=key
  notice.value=''
  return load('全部')
}
async function perform(fn){
  if(busy.value) return
  error.value=notice.value=''
  busy.value=true
  try{await fn()}catch(e){
    if(e.status===401 && user.value) return expire()
    const msg=({400:mode.value==='compose'?'请检查标题、正文及图片格式与尺寸。':'请检查填写的内容。',401:'账号或密码不正确。',409:'该账号已经注册，请换一个或直接登录。',413:'图片过大，请选择更小的文件。'})[e.status] || '操作未确认，请刷新后核对。'
    if(dialog.value.open) error.value=msg
    else notice.value=msg
  }finally{busy.value=false}
}
function submit(){
  return perform(async()=>{
    if(mode.value==='compose'){
      let data={category:topic.value,title:title.value,body:body.value}
      if(photo.value){
        const form=new FormData()
        for(const [key,value] of Object.entries(data)) form.append(key,value)
        form.append('image',photo.value)
        data=form
      }
      await request('posts',data,true)
      title.value=body.value=''
      clearPhoto()
      dialog.value.close()
      scope.value='all'
      member.value=null
      notice.value='发布成功。'
      await load(topic.value)
    }else{
      const data={username:username.value,password:password.value}
      if(mode.value==='register') data.nickname=nickname.value
      const result=await request('auth/'+mode.value,data)
      remember(result.token)
      user.value=result.user
      dialog.value.close()
      await visit('all')
      notice.value='已登录，欢迎你，'+user.value.nickname+'。'
    }
  })
}
async function logout(){
  busy.value=true
  try{
    await request('auth/logout',{},true)
    notice.value='已退出登录。'
  }catch{notice.value='已清除本页登录信息。'}
  finally{reset();await load('全部');busy.value=false}
}
function profile(id){
  if(!id) return
  return perform(async()=>{
    member.value=await request('members/'+id,null,!!user.value)
    dialog.value.close()
    scope.value='all'
    await load('全部')
    window.scrollTo(0,0)
  })
}
function show(post){
  return perform(async()=>{
    const base='discussion/'+post.id
    const [item,rows]=await Promise.all([request(base,null,!!user.value),request(base+'/comments')])
    detail.value=item
    comments.value=rows
    reply.value=null
    comment.value=''
    open('detail')
    if(user.value) await request('posts/'+post.id+'/view',{},true)
  })
}
function follow(id,active){
  if(!user.value) return open('login')
  return perform(async()=>{
    await request('members/'+id+'/follow',{enabled:!active},true)
    for(const p of [...posts.value,detail.value]) if(p?.authorId===id) p.following=!active
    if(member.value?.id===id) member.value=await request('members/'+id,null,true)
    if(scope.value==='following') await load()
  })
}
function patch(item){
  posts.value=posts.value.map(p=>p.id===item.id?item:p)
  if(detail.value?.id===item.id) detail.value=item
}
function mark(p,kind){
  if(!user.value) return open('login')
  return perform(async()=>{
    const enabled=!(kind==='like'?p.liked:p.saved)
    await request('posts/'+p.id+'/marks/'+kind,{enabled},true)
    patch(await request('discussion/'+p.id,null,true))
    if(scope.value==='saved' && kind==='save') await load()
  })
}
function send(){
  return perform(async()=>{
    const id=detail.value.id
    await request('posts/'+id+'/comments',{body:comment.value,parentId:reply.value?.id},true)
    comment.value=''
    reply.value=null
    comments.value=await request('discussion/'+id+'/comments')
    patch(await request('discussion/'+id,null,true))
  })
}
onMounted(async()=>{
  try{if(loggedIn()) user.value=await request('auth/me',null,true)}
  catch{forget();notice.value='请重新登录。'}
  restoring.value=false
  await load()
})
</script>
<template>
<header><div class="bar">
  <strong @click="visit('all')"><Layers/>像素里</strong><small>数码社区</small>
  <div class="space"></div>
  <template v-if="user">
    <button class="link name" @click="profile(user.id)">{{user.nickname}}</button>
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
    <h1>{{member?'个人主页':scopes[scope]}}</h1>
    <button class="primary" :disabled="restoring||busy" @click="open(user?'compose':'login')"><Plus/>发布讨论</button>
  </div>
  <div v-if="member" class="identity">
    <button class="link" @click="visit('all')">← 返回社区</button>
    <h2>{{member.nickname}} <small v-if="member.sample">示例作者</small></h2>
    <div class="row"><p>{{member.posts}} 篇讨论 · {{member.fans}} 粉丝 · {{member.following}} 关注</p>
    <button v-if="user?.id!==member.id" @click="follow(member.id,member.followed)">{{member.followed?'取消关注':'关注作者'}}</button></div>
  </div>
  <div class="mobile-tabs" v-if="user">
    <button v-for="(label,key) in scopes" :key="key" :class="{chosen:scope===key&&!member}" @click="visit(key)">{{label}}</button>
  </div>
  <nav aria-label="产品分类">
    <button v-for="name in categories" :key="name" :aria-pressed="category===name" @click="load(name)">{{name}}</button>
  </nav>
  <p role="status" v-if="notice">{{notice}}</p>
  <div aria-live="polite">
    <p v-if="state==='loading'">正在读取讨论…</p>
    <p v-else-if="state==='error'">无法读取帖子。 <button @click="load()">重试</button></p>
    <article v-else-if="!posts.length" class="empty">
      <MessageSquareText/><h2>{{scope==='mine'?'你在这里还没有发帖':scope==='saved'?'这个分类还没有收藏':scope==='following'?'关注作者后，在这里看新帖':'这个分类暂时没有帖子'}}</h2>
      <button @click="visit('all')">查看全部讨论</button>
    </article>
    <template v-else>
      <PostCard v-for="p in posts" :key="p.id" :post="p" :user="user" :busy="busy" @mark="mark" @profile="profile" @show="show" @follow="follow"/>
      <button v-if="more" class="more" @click="load(category,true)" :disabled="state==='more'">{{state==='more'?'正在加载…':'加载更多'}}</button>
    </template>
  </div>
</section>
<aside>
  <div class="card hub">
    <h3>{{user?user.nickname:'欢迎来到像素里'}}</h3>
    <p>{{user?'@'+user.username:'记录一次体验，分享一份选择。'}}</p>
    <button v-for="(label,key) in scopes" :key="key" :class="{chosen:scope===key&&!member}" @click="visit(key)">{{label}}<ChevronRight/></button>
    <button v-if="user" @click="profile(user.id)">个人主页<ChevronRight/></button>
    <button v-else @click="open('login')">登录后参与讨论<ChevronRight/></button>
  </div>
  <div class="card guide">
    <h3><CodeXml/> 跟着请求读代码</h3>
    <p>切换分类或收藏夹，观察请求参数。</p>
    <b>01　列表请求</b><code>GET /api/{{decodeURIComponent(path)}}</code>
    <b>02　服务端筛选</b><code>CommunityService.list()</code>
    <b>03　当前列表</b><p>{{posts.length}} 条讨论</p>
    <details><summary>查看帖子 JSON</summary><pre>{{JSON.stringify(posts,null,2)}}</pre></details>
    <p>带“示例”的帖子和配图用于教学演示。</p>
  </div>
</aside>
</main>
<dialog ref="dialog" :class="{wide:mode==='detail'}" aria-labelledby="dialog-title" @close="password=''" @cancel="busy && $event.preventDefault()">
  <div class="row"><h2 id="dialog-title">{{heading}}</h2><button aria-label="关闭" :disabled="busy" class="link" @click="dialog.close()"><X/></button></div>
  <template v-if="mode==='detail' && detail">
    <PostCard :full="true" :post="detail" :user="user" :busy="busy" @mark="mark" @profile="profile" @follow="follow"/>
    <h3>评论 · {{comments.length}}</h3>
    <div v-for="c in comments" :key="c.id" class="comment" :class="{nested:c.parentId}">
      <div class="row">
        <b>{{c.nickname}} <small v-if="c.replyTo">回复 {{c.replyTo}}</small></b>
        <button class="link" @click="user ? reply=c : open('login')">回复</button>
      </div>
      <p>{{c.body}}</p>
    </div>
    <form v-if="user" @submit.prevent="send">
      <button type="button" v-if="reply" @click="reply=null">回复 {{reply.nickname}} · 取消</button>
      <textarea v-model.trim="comment" aria-label="评论内容" placeholder="说说你的看法…" maxlength="500" rows="2"></textarea>
      <button class="primary" :disabled="busy||!comment">{{reply?'发布回复':'发布评论'}}</button>
    </form>
    <button v-else class="link" @click="open('login')">登录后评论</button>
    <p role="alert" v-if="error">{{error}}</p>
  </template>
  <form v-else @submit.prevent="submit">
    <template v-if="mode==='compose'">
      <label>分类<select v-model="topic"><option v-for="t in categories.slice(1)" :key="t">{{t}}</option></select></label>
      <label>标题<input v-model.trim="title" maxlength="100" required placeholder="分享一个使用体验"></label>
      <label>正文<textarea v-model.trim="body" maxlength="2000" rows="5" required placeholder="从你最在意的细节说起…"></textarea></label>
      <label class="picker"><ImagePlus/> 可选配图 · JPG / PNG，最多 5 MB
        <input type="file" accept="image/jpeg,image/png" @change="choosePhoto"></label>
      <template v-if="preview"><img class="preview" :src="preview" alt="配图预览"><button type="button" @click="clearPhoto">移除配图</button></template>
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
