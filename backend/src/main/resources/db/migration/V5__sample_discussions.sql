-- Fictional accounts have a reserved name outside the sign-in alphabet.
INSERT INTO accounts(username,nickname,password_hash) VALUES
('sample.0','木禾','disabled'),
('sample.1','白噪声','disabled'),
('sample.2','橙子画室','disabled'),
('sample.3','桥下有风','disabled'),
('sample.4','蓝桉','disabled'),
('sample.5','麦粒','disabled'),
('sample.6','小岛同学','disabled'),
('sample.7','许一帧','disabled');

INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '耳机','收纳盒到底放哪里？我的通勤包里终于有了固定位置','以前耳机盒和钥匙混放，外壳很快就有了划痕。后来换到包内侧带拉链的小口袋，取耳机要多一步，但下车时摸一下就知道有没有落在座位上。大家更喜欢保护套还是裸用？',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.2';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '平板','拍下白板后怎么整理，才能在期末找得到','我的文件名固定写日期、课程和一个关键词，导入笔记后再用笔圈出当时没听懂的地方。月底复习直接搜关键词。有时候老师一节课擦三次板，我会额外加上顺序号。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.7';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '手机','小屏手机和大屏手机，公交车上试一次就有答案吗？','平时回消息，小屏的单手操作很方便。晚上看图纸和长文时，大屏又能少放大好几次。我借朋友的备用机用了两天，才发现自己每天看地图的时间比想象中长。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.1';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '电脑','装好新电脑后，我给项目文件做了一次恢复演练','之前我只确认备份文件夹里有东西，从没试过能不能重新打开。这次把一个小练习项目恢复到新目录，发现缺了字体和一份示例配置。最后补了一份说明，记录从空目录跑起来需要哪些步骤。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.5';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '平板','分屏看 PDF，笔记放左边还是右边？','我是左撇子，之前一直照着教程把笔记放右边，写字时手就会挡住左边的原文。把布局镜像一下，摘录公式舒服多了。如果文档是双栏排版，我会把页面放大到单栏再读。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.6';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '手机','同一扇窗，超广角和两倍视角各拍一次','超广角可以把整间屋子装进画面，窗框稍微歪一点就很明显。退到走廊用两倍视角，只留下窗台、绿植和光影，反而更像我当时看到的样子。下一次想固定站位再比较一组。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.3';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '耳机','耳机自动切换设备，有时太积极了','一边用电脑听课一边刷手机，偶尔一个自动播放的视频就把声音抢走了。我最后只在需要接电话的时段开双设备连接。有没有人找到既能保留通话，又不让短视频打断电脑的方法？',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.4';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '电脑','宿舍机械键盘试用，室友最先听见的是空格键','我把手机放在室友桌上录了一小段打字声。普通字母键听起来还好，空格和回车的声音却十分突出。换了桌垫后敲击声低了一些，深夜写作业我还是会换回薄膜键盘。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.0';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '平板','类纸膜撕下来之后，画线和看电影各有什么变化','贴膜时画长直线比较容易控制，但浅色背景上总觉得有一层颗粒。取下来以后电影字幕干净多了，画画却得重新适应笔尖的滑动。我现在用可拆的膜，最烦的是每次都要清理边缘的小灰点。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.2';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '耳机','眼镜和头戴耳机一起戴，半小时后才知道舒不舒服','刚戴上的时候感觉很柔软，过了一节网课，镜腿后面开始有明显压迫感。换一副细镜腿眼镜后好了一些。打算再试两款耳罩更深的，看看是夹力还是耳罩形状影响更大。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.5';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '电脑','剪一段三分钟的短片，我会先拿自己的素材试机','店里的演示视频播放很顺，换成我手机拍的几段素材，拖动时间线的感觉就不一样。我更在意加完字幕和调色后能不能快速预览。大家比较电脑时，会测试导出速度还是先试剪辑手感？',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.3';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '手机','相册越整理越乱，我给截图设了一个临时区','以前每次清理相册都要翻一遍付款截图和课程表。现在截图先收进临时相册，周末只看这一组，值得留的再按课程、票据和灵感分类。最大的变化是找上周老师发的板书快多了。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.7';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '平板','键盘保护套用了两周，最后我带回了一块轻薄支架','写长报告时实体键盘真的好用，坐在教室的小桌板前却常常没法完全展开。现在长文回宿舍写，出门只带支架和笔。想买键盘套的同学可以先量一量自己最常用的桌板有多深。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.0';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '耳机','通勤和跑步都用一副耳机，最难兼顾的是佩戴','坐地铁希望隔音，跑步又得听见周围的动静。我尝试过换不同的模式，但耳机在跑动时的稳定程度，站在柜台前很难判断。现在试戴会多做几次低头和转头，眼镜腿也要一起试。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.1';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '手机','毕业旅行带充电宝还是多带一个小充电头','我把上次出门一天的用电记了下来。最耗电的时段集中在导航和拍视频，中午吃饭却总有机会补电。现在纠结的是背包重量和找插座的麻烦。大家出去玩会为了轻一点放弃充电宝吗？',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.6';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '电脑','从双屏回到单屏，代码和文档怎么摆？','双屏用了半年，我发现副屏经常只开着聊天窗口。最近试着把主屏分成左右两栏，左边编辑器，右边浏览器，终端按需呼出。查很长的接口文档时还是怀念竖屏。做前端的朋友更喜欢哪种布局？',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.4';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '耳机','开会时同事说有风声，问题出在麦克风的位置','我在窗边录了两段相同长度的自我介绍。第一段正对风扇，第二段转了个方向，回放差异很明显。听音乐时降噪很舒服，录出来的声音却可能完全不同。现在买耳机前我会先找一段真实通话录音。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.7';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '平板','把海边的速写搬上平板，我只开了三个图层','底层铺海和天空，中间画灯塔与屋顶，最上面用干笔刷添树枝。以前每加一种颜色就新建图层，最后反而找不到自己画的窗户。这次把白色留给纸面，红屋顶只画了两遍。配图是我想练习的水彩效果。',nickname,id,CURRENT_TIMESTAMP,'tablet',TRUE FROM accounts WHERE username='sample.2';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '电脑','扩展坞一插上桌面就乱，最后留了哪几根线','我先按拔插频率给线材排了个队。显示器和网线常驻桌后，读卡器放手边，充电线单独贴了个小标签。搬动电脑时只要检查一侧的接口。整理前后最明显的区别，是下课拔线时不再顺手带倒桌上的杯子。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.5';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '手机','雨夜拍街景，我等的是橙色骑车人经过的那一秒','雨停前在屋檐下等了十分钟。先找到地面积水里的一块蓝色倒影，再把画面里的亮灯压暗一点，最后等有人穿过亮区。前几张只顾着拍反光，车轮都被切掉了。退后两步留出路面，照片才有了方向感。配图用来演示构图。',nickname,id,CURRENT_TIMESTAMP,'rain',TRUE FROM accounts WHERE username='sample.3';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '平板','用平板做课堂笔记，一个学期后留下的三个模板','上课时我只用带窄边栏的方格纸，左侧记老师反复提到的概念，右侧写例题。实验课换成空白纸，便于贴截图。第三种是复习用的问答卡，考前遮住答案就能自测。最花时间的反而是给各节课统一命名。',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.6';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '耳机','左右耳一定要用同一个尺寸的耳塞吗？','试戴的时候我一直成对换耳塞，左耳合适了，右耳却总往外滑。后来把三种尺寸摊开，左边用中号、右边用小号，走完一段通勤路也不用反复调整。我会先不开音乐说几句话，再试着走两圈，最后听同一段鼓点。你们平常怎么选？',nickname,id,CURRENT_TIMESTAMP,'buds',TRUE FROM accounts WHERE username='sample.1';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '手机','换机后第一天，我把通知分成了三组','电话和家人消息保留声音，快递和日程只震动，购物推送直接关掉。原本以为会错过消息，结果最先发现的是取件码得单独保留。你们还有哪些应用值得放在第一组？',nickname,id,CURRENT_TIMESTAMP,NULL,TRUE FROM accounts WHERE username='sample.4';
INSERT INTO posts(category,title,body,author,author_id,published_at,showcase,sample_post)
SELECT '电脑','桌深只有 55 厘米，我把笔记本架了起来','小桌子最难安排的是键盘和手腕。以前电脑靠墙，屏幕太远；拉到面前，手肘又没地方放。我用几本旧杂志试了三种高度，最后才买支架。现在外接一把短键盘，右边终于能摊开笔记本。唯一麻烦的是视频会议时镜头有些高，还得临时往下调。',nickname,id,CURRENT_TIMESTAMP,'desk',TRUE FROM accounts WHERE username='sample.0';
