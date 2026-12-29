<script setup>
import {Heart,Bookmark,MessageCircle} from 'lucide-vue-next'
defineProps(['post','user','full','busy'])
defineEmits(['profile','follow','show','mark'])
</script>
<template>
<article :class="{full}">
  <div class="meta">
    <button class="by" @click="$emit('profile',post.authorId)" :disabled="!post.authorId">
      <strong class="avatar" :class="'tone'+(post.authorId%4)">{{post.author.slice(0,1)}}</strong>
      {{post.author}}
    </button>
    <small v-if="post.sample">示例</small>
    <small>{{post.publishedAt.slice(5,10)}}</small>
    <b v-if="user && post.authorId===user.id">我</b>
    <button v-else-if="post.authorId" class="follow" :disabled="busy" @click="$emit('follow',post.authorId,post.following)">{{post.following?'已关注':'＋ 关注'}}</button>
  </div>
  <component :is="full?'div':'button'" class="post-content" :class="{illustrated:post.image}" @click="!full && $emit('show',post)">
    <div><h2>{{post.title}}</h2><p>{{post.body}}</p></div>
    <img v-if="post.image" :src="post.image" loading="lazy" :alt="post.title+'配图'">
  </component>
  <div class="tools">
    <span class="tag">{{post.category}}</span>
    <div class="space"></div>
    <button :class="{loved:post.liked}" :aria-label="post.liked?'取消点赞':'点赞'" :disabled="busy" @click="$emit('mark',post,'like')"><Heart/>{{post.likes||'点赞'}}</button>
    <button v-if="!full" aria-label="查看评论" @click="$emit('show',post)"><MessageCircle/>{{post.comments||'评论'}}</button>
    <button :class="{saved:post.saved}" :aria-label="post.saved?'取消收藏':'收藏'" :disabled="busy" @click="$emit('mark',post,'save')"><Bookmark/>{{post.saves||'收藏'}}</button>
  </div>
</article>
</template>
