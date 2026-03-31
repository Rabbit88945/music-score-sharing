<template>
  <div class="front-container" style="width: 65%">
    <div class="card" style="padding: 20px; display: flex; grid-gap: 20px; margin-bottom: 10px">
      <img v-if="data.goods.img" :src="data.goods.img" alt="" style="width: 300px; height: 300px">
      <div v-else style="width: 300px; height: 300px; background-color: #f0f0f0; display: flex; align-items: center; justify-content: center; color: #999">暂无图片</div>
      <div style="flex: 1">

        <div style="display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 10px">
          <div style="font-size: 22px; font-weight: bold; line-height: 25px; flex: 1">
            <el-tag style="margin-right: 5px; float: left; background-color: red; color: white" type="danger" v-if="data.goods.recommend === '是'">推荐</el-tag>
            {{ data.goods.name || '加载中...' }}
          </div>
          <div style="font-size: 14px; color: #999; white-space: nowrap; margin-left: 10px;">
            {{ formatTime(data.goods.time) }}
          </div>
        </div>

        <!-- 作者信息 -->
        <div style="margin-bottom: 15px; display: flex; align-items: center; gap: 10px; justify-content: space-between;">
          <div style="display: flex; align-items: center; gap: 10px;">
            <el-popover
              placement="right"
              :width="280"
              trigger="hover"
              v-if="data.goods.userId"
            >
              <template #reference>
                <img 
                  :src="getUserAvatar(data.goods.userId)" 
                  alt="作者" 
                  style="width: 40px; height: 40px; border-radius: 50%; object-fit: cover; cursor: pointer;" 
                />
              </template>
              <div style="text-align: center;">
                <img 
                  :src="getUserAvatar(data.goods.userId)" 
                  alt="作者" 
                  style="width: 80px; height: 80px; border-radius: 50%; object-fit: cover; margin-bottom: 10px;" 
                />
                <div style="font-size: 16px; font-weight: bold; margin-bottom: 5px;">{{ data.goods.userName || '未知作者' }}</div>
                <div style="font-size: 13px; color: #999; margin-bottom: 15px;">乐谱创作者</div>
                
                <!-- 显示作品数和人气数 -->
                <div style="display: flex; justify-content: space-around; margin-bottom: 15px; padding: 10px; background-color: #f5f5f5; border-radius: 5px;">
                  <div style="text-align: center;">
                    <div style="font-size: 18px; font-weight: bold; color: #333;">{{ data.goods.goodsCount || 0 }}</div>
                    <div style="font-size: 12px; color: #999;">作品数</div>
                  </div>
                  <div style="width: 1px; background-color: #e0e0e0;"></div>
                  <div style="text-align: center;">
                    <div style="font-size: 18px; font-weight: bold; color: #ff6b6b;">{{ data.goods.viewCount || 0 }}</div>
                    <div style="font-size: 12px; color: #999;">人气数</div>
                  </div>
                </div>
                
                <div style="display: flex; gap: 10px; justify-content: center;">
                  <el-button 
                    v-if="data.user && data.user.id && data.goods.userId !== data.user.id" 
                    size="small" 
                    type="primary" 
                    @click="openChatWithAuthor"
                  >
                    <el-icon><ChatDotRound /></el-icon> 发私信
                  </el-button>
                  <el-button 
                    v-if="data.user && data.user.id" 
                    size="small" 
                    type="danger" 
                    @click="reportGoodsFromPopover"
                  >
                    <el-icon><WarningFilled /></el-icon> 举报
                  </el-button>
                </div>
              </div>
            </el-popover>
            <!-- 当没有 userId 时，直接显示头像 -->
            <img 
              v-if="!data.goods.userId" 
              :src="data.goods.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
              alt="作者" 
              style="width: 40px; height: 40px; border-radius: 50%; object-fit: cover;" 
            />
            <div>
              <div style="font-size: 14px; color: #666;">作者：<span style="color: #333; font-weight: 500;">{{ data.goods.userName || '未知作者' }}</span></div>
            </div>
          </div>
          
          <!-- 收藏和举报按钮移到右边 -->
          <div style="display: flex; gap: 15px; align-items: center;">
            <div style="cursor: pointer; color: #666" @click="addCollect" v-if="!data.userCollect?.id">
              <el-icon style="position: relative; top: 3px" size="18"><Star /></el-icon>收藏
            </div>
            <div style="cursor: pointer; color: orange" @click="removeCollect" v-if="data.userCollect?.id">
              <el-icon style="position: relative; top: 3px" size="18"><StarFilled /></el-icon>已收藏
            </div>
            <div style="cursor: pointer; color: #ff4444" @click="reportGoods" v-if="data.user && data.user.id">
              <el-icon style="position: relative; top: 3px" size="18"><WarningFilled /></el-icon>举报
            </div>
          </div>
        </div>

        
        
        <!-- 显示难度信息 -->
        <div style="margin-bottom: 20px">
          <el-tag 
            :type="getDifficultyType(data.goods.difficulty)"
            size="large"
          >
            难度：{{ data.goods.difficulty || '简单' }}
          </el-tag>
        </div>

        <div style="margin-bottom: 20px; font-size: 14px; padding: 10px; border-radius: 5px; background-color: #eff6fd; line-height: 25px; text-align: justify" v-if="data.goods.description">{{ data.goods.description }}</div>
        <div style="margin-bottom: 20px; font-size: 14px; padding: 10px; border-radius: 5px; background-color: #eff6fd; line-height: 25px; text-align: justify" v-else>暂无简介</div>
        <div>
          <div style="display: flex; align-items: center; grid-gap: 10px; margin-bottom: 20px">
            <el-button v-if="data.goods.status === '上架'" @click="downloadFree" style="height: 40px" type="success">免费下载</el-button>
          </div>
          <div style="margin-top: 10px; color: #666">虚拟产品一经交付，故不支持退货退款，下单前请仔细确认需求，感谢您的理解与支持！</div>
        </div>
      </div>
    </div>
    <div class="card" style="padding: 20px; margin-bottom: 50px">
      <div  style="font-size: 20px; padding-bottom: 10px; border-bottom: #ddd 2px solid">
        <span @click="changeTab('乐谱详情')" style="cursor: pointer" :class="{'current-active': data.current === '乐谱详情'}">乐谱详情</span>
        <span @click="changeTab('乐谱评论')" :class="{'current-active': data.current === '乐谱评论'}" style=" cursor: pointer; margin-left: 20px">乐谱评论</span>
        <span @click="changeTab('改编版本')" :class="{'current-active': data.current === '改编版本'}" style=" cursor: pointer; margin-left: 20px">改编版本</span>
      </div>
      <div v-if="data.current === '乐谱详情'" style="padding: 10px; min-height: 700px" v-html="data.goods.content || '暂无详情内容'"></div>
      <div v-if="data.current === '乐谱评论'" style="min-height: 700px">
        <!-- 添加评论表单 -->
        <div v-if="data.user && data.user.id" style="padding: 20px; margin-top: 20px; border-bottom: 1px solid #eee;">
          <h3>发表评论</h3>
          <el-form ref="commentFormRef" :model="data.commentForm" :rules="data.commentRules" style="margin-top: 15px;">
            <el-form-item label="内容" prop="content" :label-width="'80px'">
              <el-input type="textarea" :rows="4" v-model="data.commentForm.content" autocomplete="off" placeholder="请输入评价内容" />
            </el-form-item>
            <el-form-item :label-width="'80px'">
              <el-button type="primary" @click="submitComment">提交评论</el-button>
            </el-form-item>
          </el-form>
        </div>
        <div v-else style="padding: 20px; margin-top: 20px; border-bottom: 1px solid #eee; text-align: center; color: #666">
          请先<a href="/login" style="color: #1890ff;">登录</a>再发表评论
        </div>

        <div v-if="data.commentList.length === 0" style="padding: 50px; text-align: center; color: #666">暂无评论...</div>
        <div v-if="data.commentList.length > 0" style="padding: 20px;">
          <!--     评论列表     -->
          <div v-for="(item, index) in data.commentList" :key="item.id" style="display: flex; grid-gap: 10px; padding: 10px 0;
          border-bottom: 1px solid #ddd" :style="{ 'borderWidth':index === data.commentList.length - 1 ? 0 : '1px'}">
            <!-- 评论者头像带悬浮框 -->
            <el-popover
              placement="right"
              :width="280"
              trigger="hover"
              v-if="item.userId"
            >
              <template #reference>
                <img 
                  :src="item.userAvatar" 
                  alt="用户" 
                  style="width: 50px; height: 50px; border-radius: 50%; cursor: pointer; object-fit: cover;" 
                />
              </template>
              <div style="text-align: center;">
                <img 
                  :src="item.userAvatar" 
                  alt="用户" 
                  style="width: 80px; height: 80px; border-radius: 50%; object-fit: cover; margin-bottom: 10px;" 
                />
                <div style="font-size: 16px; font-weight: bold; margin-bottom: 5px;">{{ item.userName || '未知用户' }}</div>
                <div style="font-size: 13px; color: #999; margin-bottom: 15px;">评论者</div>
                
                <!-- 显示作品数和人气数 -->
                <div style="display: flex; justify-content: space-around; margin-bottom: 15px; padding: 10px; background-color: #f5f5f5; border-radius: 5px;">
                  <div style="text-align: center;">
                    <div style="font-size: 18px; font-weight: bold; color: #333;">{{ item.goodsCount || 0 }}</div>
                    <div style="font-size: 12px; color: #999;">作品数</div>
                  </div>
                  <div style="width: 1px; background-color: #e0e0e0;"></div>
                  <div style="text-align: center;">
                    <div style="font-size: 18px; font-weight: bold; color: #ff6b6b;">{{ item.viewCount || 0 }}</div>
                    <div style="font-size: 12px; color: #999;">人气数</div>
                  </div>
                </div>
                
                <div style="display: flex; gap: 10px; justify-content: center;">
                  <el-button 
                    v-if="data.user && data.user.id && item.userId !== data.user.id" 
                    size="small" 
                    type="primary" 
                    @click="openChatWithCommenter(item)"
                  >
                    <el-icon><ChatDotRound /></el-icon> 发私信
                  </el-button>
                  <el-button 
                    v-if="data.user && data.user.id" 
                    size="small" 
                    type="danger" 
                    @click="reportUserFromCommentPopover(item)"
                  >
                    <el-icon><WarningFilled /></el-icon> 举报
                  </el-button>
                </div>
              </div>
            </el-popover>
            <img 
              v-else 
              :src="item.userAvatar" 
              alt="用户" 
              style="width: 50px; height: 50px; border-radius: 50%; object-fit: cover;" 
            />
            <div style="flex: 1">
              <div>
                <span>{{ item.userName }}</span>
                <span style="color: #666; font-size: 13px;margin-left: 10px">{{ item.time }}</span>
                <!-- 举报评论按钮，对非自己发布的评论显示 -->
                <el-button 
                  v-if="data.user && data.user.id && item.userId !== data.user.id" 
                  size="small" 
                  type="danger" 
                  @click="reportComment(item)"
                  style="float: right; margin-top: -3px; padding: 3px 8px; height: auto; font-size: 12px;"
                >
                  <el-icon><WarningFilled /></el-icon> 举报
                </el-button>
                <!-- 删除链接，仅对自己发布的评论显示 -->
                <a v-if="data.user && data.user.id && item.userId === data.user.id" 
                   @click="deleteComment(item.id)"
                   style="float: right; margin-top: -3px; color: #999; text-decoration: underline; cursor: pointer; margin-right: 10px;"
                   :class="{'comment-delete-hover': item.id === data.hoverDeleteId, 'comment-delete-active': item.id === data.activeDeleteId}"
                   @mouseenter="data.hoverDeleteId = item.id"
                   @mouseleave="data.hoverDeleteId = null">删除</a>
              </div>
              <div>{{ item.content }}</div>
            </div>
          </div>
          <div style="margin-top: 20px">
            <el-pagination layout="total,prev, pager, next" v-model:page-size="data.pageSize"
                           @current-change="loadComment" v-model:current-page="data.pageNum" :total="data.total"/>
          </div>
        </div>

      </div>
      <div v-if="data.current === '改编版本'" style="min-height: 700px">
        <div style="padding: 20px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px">
            <h3>改编版本时间线</h3>
            <el-button v-if="data.user && data.user.id" type="primary" @click="showCreateAdaptationDialog">创建改编版本</el-button>
            <div v-else style="color: #666">请先<a href="/login" style="color: #1890ff;">登录</a>再创建改编版本</div>
          </div>
          
          <!-- 版本时间线 -->
          <div v-if="data.adaptationList.length === 0" style="padding: 50px; text-align: center; color: #666">暂无改编版本...</div>
          <div v-if="data.adaptationList.length > 0" style="position: relative; padding-left: 30px">
            <!-- 时间线 -->
            <div style="position: absolute; left: 10px; top: 0; bottom: 0; width: 2px; background-color: #e0e0e0"></div>
            
            <div v-for="(item, index) in data.adaptationList" :key="item.id" style="position: relative; margin-bottom: 30px; padding-left: 20px">
              <!-- 时间线节点 -->
              <div style="position: absolute; left: -24px; top: 0; width: 10px; height: 10px; border-radius: 50%; background-color: #1890ff; border: 3px solid #fff; box-shadow: 0 0 0 2px #1890ff"></div>
              
              <!-- 版本卡片 -->
              <div style="padding: 15px; border: 1px solid #eee; border-radius: 5px; background-color: #fafafa">
                <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 10px">
                  <div style="display: flex; align-items: center; gap: 10px">
                    <img :src="item.userAvatar" alt="" style="width: 40px; height: 40px; border-radius: 50%">
                    <div>
                      <div style="font-weight: bold; font-size: 16px">{{ item.versionName }}</div>
                      <div style="font-size: 13px; color: #666">
                        创作者：{{ item.userName }} · {{ formatTime(item.createTime) }}
                      </div>
                    </div>
                  </div>
                  <el-tag :type="getStatusType(item.status)" size="small">{{ item.status }}</el-tag>
                </div>
                
                <div v-if="item.description" style="margin-bottom: 10px; color: #666; line-height: 1.6">{{ item.description }}</div>
                
                <div v-if="item.img" style="margin-bottom: 10px">
                  <img :src="item.img" alt="版本封面" style="max-width: 200px; max-height: 150px; border-radius: 5px">
                </div>
                
                <div style="display: flex; gap: 10px; margin-top: 10px">
                  <el-button size="small" @click="viewAdaptationDetail(item)">查看详情</el-button>
                  <el-button v-if="item.document" size="small" type="success" @click="downloadAdaptationDocument(item)">下载文档</el-button>
                  <ChatButton
                    v-if="data.user && data.user.id && item.userId !== data.user.id"
                    :user-id="item.userId"
                    :user-name="item.userName"
                    :user-avatar="item.userAvatar"
                  />
                </div>
                
                <!-- 显示层级信息 -->
                <div v-if="item.level > 0" style="margin-top: 10px; padding-top: 10px; border-top: 1px dashed #ddd; font-size: 13px; color: #999">
                  这是第 {{ item.level + 1 }} 代改编版本
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <el-dialog title="下单信息" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding-right: 30px">
        <el-form-item label="配送类型" prop="deliverType">
          <el-radio-group v-model="data.form.deliverType">
            <el-radio-button label="不需要实物" value="不需要实物"></el-radio-button>
            <el-radio-button label="快递" value="快递"></el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="收货地址" prop="address" v-if="data.form.deliverType === '快递'">
          <el-input v-model="data.form.address" type="textarea" :rows="3" placeholder="请输入详情地址,包括联系人，联系电话，地址详情"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <div style="color: #999; font-size: 14px;">
          <i class="el-icon-info" style="margin-right: 5px;"></i>
          超过五个乐谱官方帮你打印成册
        </div>
        <div>
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="addOrder">确 定</el-button>
        </div>
      </div>
      </template>
    </el-dialog>
    
    <!-- 创建改编版本对话框 -->
    <el-dialog title="创建改编版本" width="50%" v-model="data.adaptationDialogVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="adaptationFormRef" :model="data.adaptationForm" :rules="data.adaptationRules" label-width="100px">
        <el-form-item label="版本名称" prop="versionName">
          <el-input v-model="data.adaptationForm.versionName" placeholder="例如：钢琴独奏版、吉他弹唱版等" />
        </el-form-item>
        <el-form-item label="父版本" prop="parentId">
          <el-select v-model="data.adaptationForm.parentId" placeholder="选择基于哪个版本进行改编（可选）" clearable style="width: 100%">
            <el-option label="原版（不选则为基于原版改编）" :value="null" />
            <el-option 
              v-for="item in data.existingAdaptations" 
              :key="item.id" 
              :label="item.versionName + ' - ' + item.userName" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="版本描述" prop="description">
          <el-input type="textarea" :rows="3" v-model="data.adaptationForm.description" placeholder="简要描述这个改编版本的特点" />
        </el-form-item>
        <el-form-item label="改编内容" prop="content">
          <el-input type="textarea" :rows="6" v-model="data.adaptationForm.content" placeholder="详细描述改编的内容，包括和弦变化、节奏调整等" />
        </el-form-item>
        <el-form-item label="封面图片" prop="img">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
          >
            <img v-if="data.adaptationForm.img" :src="data.adaptationForm.img" class="avatar" style="max-height: 150px; border-radius: 5px">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="文档文件" prop="document">
          <el-upload
            :action="uploadUrl"
            :limit="1"
            :on-success="handleDocumentSuccess"
            :before-upload="beforeDocumentUpload"
          >
            <el-button type="primary">上传文档</el-button>
            <div v-if="data.adaptationForm.document" style="margin-top: 10px; color: #666">
              已上传：{{ getFileName(data.adaptationForm.document) }}
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.adaptationDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAdaptation">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import router from "@/router";
import request from "@/utils/request";
import {ElMessage, ElMessageBox} from "element-plus";
import ChatButton from "@/components/ChatButton.vue";

const formRef = ref()
const commentFormRef = ref()
const adaptationFormRef = ref()

// 文件上传基础 URL
const uploadUrl = 'http://localhost:9090/files/upload'

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  id: null,
  goods: {},
  num: 1,
  current: '乐谱详情',
  commentList: [],
  pageNum: 1,
  pageSize: 5,
  total: 0,
  userCollect: {},
  form: {},
  formVisible : false,
  commentForm: { score: 0 },
  hoverDeleteId: null,  // 鼠标悬停的删除链接 ID
  activeDeleteId: null, // 正在执行删除动画的 ID
  // 改编版本相关数据
  adaptationList: [],
  existingAdaptations: [], // 已有的改编版本（用于选择父版本）
  adaptationForm: {},
  adaptationDialogVisible: false,
  rules : {
    deliverType: [
      { required: true, message: '请选择配送类型', trigger: 'change' }
    ],
    address: [
      { required: true, message: '请填写收货地址', trigger: 'blur' }
    ]
  },
  commentRules: {
    score: [
      { required: true, message: '请输入评分', trigger: 'change' },
    ],
    content: [
      { required: true, message: '请输入内容', trigger: 'blur' },
    ]
  },
  adaptationRules: {
    versionName: [
      { required: true, message: '请输入版本名称', trigger: 'blur' }
    ],
    description: [
      { required: true, message: '请输入版本描述', trigger: 'blur' }
    ],
    content: [
      { required: true, message: '请输入改编内容', trigger: 'blur' }
    ]
  }
})

// 获取路由参数中的 ID
const initId = () => {
  // 使用 useRoute() 获取当前路由信息
  const route = router.currentRoute.value;
  const queryId = route.query.id;
  
  console.log('当前完整路由:', route);
  console.log('路由参数:', route.query);
  console.log('乐谱 ID:', queryId);
  
  data.id = queryId;
  
  if (!data.id) {
    ElMessage.error('乐谱 ID 不能为空');
    setTimeout(() => {
      router.push('/front/home');
    }, 1500);
    return false;
  }
  return true;
}

// 改变详情或评论
const changeTab = (tabName) => {
  data.current = tabName
}

// 加载乐谱详情
const load = () => {
  if (!data.id) {
    console.error('乐谱 ID 为空，无法加载详情');
    ElMessage.error('乐谱 ID 不能为空');
    return;
  }
  
  console.log('开始加载乐谱详情，ID:', data.id);
  
  request.get('goods/selectById/' + data.id).then(res => {
    console.log('加载乐谱详情响应:', res);
    
    // 检查响应码是否为 200
    if (res.code === '200') {
      data.goods = res.data || {}
      console.log('乐谱数据:', data.goods);
      
      // 加载作者信息（作品数和浏览量）
      if (data.goods.userId) {
        loadAuthorInfo(data.goods.userId);
      }
    } else {
      // 后端返回了错误信息
      const errorMsg = res.msg || '加载乐谱详情失败';
      console.error('后端返回错误:', errorMsg, '错误码:', res.code);
      ElMessage.error(errorMsg);
    }
  }).catch(error => {
    console.error('加载乐谱详情异常:', error);
    let errorMsg = '加载失败，请稍后重试';
    
    // 解析错误信息
    if (error.response) {
      // 后端返回了错误响应
      const status = error.response.status;
      if (status === 404) {
        errorMsg = '乐谱不存在或已被删除';
      } else if (status === 500) {
        // 尝试从响应中获取具体错误信息
        if (error.response.data && error.response.data.msg) {
          errorMsg = error.response.data.msg;
        } else {
          errorMsg = '服务器内部错误，请联系管理员';
        }
      } else if (error.response.data && error.response.data.msg) {
        errorMsg = error.response.data.msg;
      }
    } else if (error.message) {
      // 网络错误或其他错误
      if (error.message.includes('Network Error')) {
        errorMsg = '网络连接失败，请检查后端服务是否启动';
      } else {
        errorMsg = error.message;
      }
    }
    
    ElMessage.error(errorMsg);
  })
}

const loadComment = () => {
  if (!data.id) {
    console.warn('乐谱 ID 为空，跳过评论加载');
    return;
  }
  
  console.log('开始加载评论，乐谱 ID:', data.id);
  
  request.get('/comment/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      goodsId: data.id
    }
  }).then(res => {
    console.log('评论加载响应:', res);
    if (res.code === '200') {
      data.commentList = res.data?.list || []
      data.total = res.data?.total || 0
      console.log('评论数据:', data.commentList);
    } else {
      console.error('加载评论失败:', res.msg)
      ElMessage.error(res.msg || '加载评论失败')
      data.commentList = []
      data.total = 0
    }
  }).catch(error => {
    console.error('加载评论异常:', error)
    let errorMsg = '加载评论失败';
    
    if (error.response && error.response.data && error.response.data.msg) {
      errorMsg = error.response.data.msg;
    } else if (error.message) {
      errorMsg = error.message;
    }
    
    ElMessage.error(errorMsg);
    data.commentList = []
    data.total = 0
  })
}

// 当前的乐谱是否被当前登录的用户收藏过
const loadCollect = () => {
  if (!data.id) {
    console.warn('乐谱 ID 为空，跳过收藏加载');
    return;
  }
  
  // 检查用户是否已登录
  if (!data.user || !data.user.id) {
    console.log('用户未登录，跳过收藏状态加载');
    data.userCollect = {};
    return;
  }
  
  console.log('开始加载收藏状态，乐谱 ID:', data.id, '用户 ID:', data.user.id);
  
  request.get('/collect/selectAll', {
    params:{
      goodsId: data.id,
      userId: data.user.id
    }
  }).then(res => {
    console.log('收藏状态响应:', res);
    if (res.code === '200') {
      if (res.data?.length > 0) {  // 查询到数据了 表示用户收藏过了
        data.userCollect = res.data[0]
        console.log('用户已收藏');
      } else {
        data.userCollect = {}
        console.log('用户未收藏');
      }
    } else {
      console.error('加载收藏信息失败:', res.msg)
      data.userCollect = {}
    }
  }).catch(error => {
    console.error('加载收藏信息异常:', error)
    data.userCollect = {}
  })
}

// 初始化所有需要 ID 的数据加载
const initData = () => {
  if (!initId()) {
    return;
  }

  // ID 获取成功后，依次加载各项数据
  console.log('开始初始化数据...');
  
  // 异步加载数据，不阻塞页面渲染
  setTimeout(() => {
    load();           // 加载乐谱详情
    loadComment();    // 加载作者信息（作品数和总浏览量）
const loadAuthorInfo = (userId) => {
  if (!userId) {
    console.warn('作者 ID 为空，跳过作者信息加载');
    return;
  }
  
  // 查询该作者的所有作品
  request.get('/goods/selectAll', {
    params: {
      userId: userId,
      status: '上架'  // 只统计上架的乐谱
    }
  }).then(res => {
    console.log('作者作品列表响应:', res);
    if (res.code === '200') {
      const authorGoods = res.data || [];
      // 作品数
      data.goods.goodsCount = authorGoods.length;
      
      // 总浏览量 = 所有作品浏览量之和
      let totalViews = 0;
      authorGoods.forEach(goods => {
        if (goods.views) {
          totalViews += goods.views;
        }
      });
      data.goods.viewCount = totalViews;
      
      console.log('作者信息：作品数=' + data.goods.goodsCount + ', 总浏览量=' + data.goods.viewCount);
    } else {
      console.error('加载作者信息失败:', res.msg);
      // 设置默认值
      data.goods.goodsCount = 0;
      data.goods.viewCount = 0;
    }
  }).catch(error => {
    console.error('加载作者信息异常:', error);
    // 设置默认值
    data.goods.goodsCount = 0;
    data.goods.viewCount = 0;
  });
};

// 加载评论
    loadCollect();    // 加载收藏状态
    loadAdaptationList(); // 加载改编版本列表
  }, 0);
}

// 页面加载时初始化数据
initData()

// 加载作者信息（作品数和总浏览量）
const loadAuthorInfo = (userId) => {
  if (!userId) {
    console.warn('作者 ID 为空，跳过作者信息加载');
    return;
  }
  
  // 查询作者所有作品
  request.get('/goods/selectAll', {
    params: {
      userId: userId,
      status: '上架'  // 只统计上架的乐谱
    }
  }).then(res => {
    console.log('作者作品列表响应:', res);
    if (res.code === '200') {
      const authorGoods = res.data || [];
      // 作品数
      data.goods.goodsCount = authorGoods.length;
      
      // 总浏览量 = 所有作品浏览量之和
      let totalViews = 0;
      authorGoods.forEach(goods => {
        if (goods.views) {
          totalViews += goods.views;
        }
      });
      data.goods.viewCount = totalViews;
      
      console.log('作者信息：作品数=' + data.goods.goodsCount + ', 总浏览量=' + data.goods.viewCount);
    } else {
      console.error('加载作者信息失败:', res.msg);
      // 设置默认值
      data.goods.goodsCount = 0;
      data.goods.viewCount = 0;
    }
  }).catch(error => {
    console.error('加载作者信息异常:', error);
    // 设置默认值
    data.goods.goodsCount = 0;
    data.goods.viewCount = 0;
  });
};

const handleAddOrder = () => {
  formRef.value.validate( valid => {
    if (valid) {
      // 由于订单功能已移除，这里改为直接下载
      downloadFree();
      data.formVisible = false;
    }
  })
}

// 取消收藏
const removeCollect = () => {
  request.delete('/collect/delete/' + data.userCollect.id).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const addCollect = () => {
  request.post('/collect/add', { goodsId: data.id, userId: data.user.id }).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 获取难度标签类型
const getDifficultyType = (difficulty) => {
  if (difficulty === '简单') {
    return 'success'; // 绿色
  } else if (difficulty === '中等') {
    return 'warning'; // 黄色
  } else if (difficulty === '困难') {
    return 'danger';  // 红色
  }
  return 'info'; // 默认灰色
}

const downloadFree = () => {
  // 实现下载逻辑
  if (data.goods.document) {
    // 下载乐谱关联的文档
    window.open(data.goods.document, '_blank');
    // 更新乐谱的下载次数
    updateDownloadCount();
  } else {
    ElMessage.warning('该乐谱暂无文档可下载');
  }
}

const updateDownloadCount = () => {
  // 更新乐谱的下载次数
  request.put('/goods/update', { id: data.id, saleCount: data.goods.saleCount + 1 }).then(res => {
    if (res.code === '200') {
      data.goods.saleCount += 1; // 本地更新计数
    }
  });
}

// 立即购买
const buyNow = () => {
  // 实现立即购买逻辑 - 先添加到购物车，然后跳转到购物车页面
  const user = JSON.parse(localStorage.getItem('system-user') || '{}');
  if (!user || !user.id) {
    ElMessage.error('请先登录');
    router.push('/login');
    return;
  }
  
  // 由于购物车功能已移除，这里可以直接下载
  downloadFree();
};

// 提交评论
const submitComment = () => {
  commentFormRef.value.validate(valid => {
    if (valid) {
      // 检查用户是否已经评论过此乐谱
      request.get('/comment/selectAll', {
        params: {
          goodsId: data.id,
          userId: data.user.id
        }
      }).then(checkRes => {
        if (checkRes.code === '200') {
          const existingComments = checkRes.data || [];
          // 检查是否已有针对此乐谱的评论
          const hasCommented = existingComments.some(comment => comment.goodsId === data.id);
          
          if (hasCommented) {
            ElMessage.warning('您已评论过此乐谱，不能重复评论');
            return;
          }
          
          // 准备评论数据
          const commentData = {
            ...data.commentForm,
            goodsId: data.id,
            userId: data.user.id,
            userName: data.user.name,
            userAvatar: data.user.avatar
          };
          
          // 提交评论
          request.post('/comment/add', commentData).then(res => {
            if (res.code === '200') {
              ElMessage.success('评论提交成功');
              // 清空表单
              data.commentForm = { score: 0 };
              // 重新加载评论列表
              loadComment();
            } else {
              ElMessage.error(res.msg);
            }
          });
        }
      });
    }
  });
};

// 删除评论
const deleteComment = (commentId) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', { type: 'warning' }).then(res => {
    // 设置活动状态，触发删除动画
    data.activeDeleteId = commentId;
    
    setTimeout(() => {
      request.delete('/comment/delete/' + commentId).then(res => {
        if (res.code === '200') {
          ElMessage.success('删除成功');
          // 重新加载评论列表
          loadComment();
        } else {
          ElMessage.error(res.msg);
          // 重置动画状态
          data.activeDeleteId = null;
        }
      }).catch(error => {
        // 出错时重置动画状态
        data.activeDeleteId = null;
      });
    }, 300); // 延迟 300 毫秒执行删除，让用户看到动画效果
  }).catch(err => {
    // 用户取消删除时重置动画状态
    data.activeDeleteId = null;
  });
};

// 从评论区弹窗打开与评论者的聊天
const openChatWithCommenter = (item) => {
  if (!item.userId) {
    ElMessage.warning('用户不存在');
    return;
  }
  
  // 跳转到消息页面并传递聊天对象信息
  router.push('/front/messageList');
  
  // 使用 sessionStorage 存储聊天对象信息
  sessionStorage.setItem('chat-target', JSON.stringify({
    userId: item.userId,
    userName: item.userName || '未知用户',
    userAvatar: item.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }));
}

// 从作者悬浮框打开与作者的聊天
const openChatWithAuthor = () => {
  if (!data.goods.userId) {
    ElMessage.warning('作者不存在');
    return;
  }
  
  // 跳转到消息页面并传递聊天对象信息
  router.push('/front/messageList');
  
  // 使用 sessionStorage 存储聊天对象信息
  sessionStorage.setItem('chat-target', JSON.stringify({
    userId: data.goods.userId,
    userName: data.goods.userName || '未知作者',
    userAvatar: data.goods.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  }));
}

// 从作者悬浮框举报用户
const reportGoodsFromPopover = () => {
  ElMessageBox.prompt('请说明举报原因，我们将尽快核实处理', '举报用户', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入举报原因',
    inputType: 'textarea',
    inputPlaceholder: '请详细描述用户存在的问题，如：发布违规内容、恶意行为等'
  }).then(({ value }) => {
    // 提交举报到后端
    request.post('/complaint/add', {
      goodsId: data.id,
      goodsName: data.goods.name,
      userId: data.user.id,
      userName: data.user.name,
      content: `【用户举报】举报用户：${data.goods.userName}, 乐谱：${data.goods.name}, 原因：${value}`,
      status: '待处理',
      type: '用户举报'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('举报提交成功，我们会尽快处理');
      } else {
        ElMessage.error(res.msg || '举报失败，请稍后重试');
      }
    }).catch(error => {
      console.error('提交举报异常:', error);
      ElMessage.error('举报提交失败，请稍后重试');
    });
  }).catch(() => {
    // 用户取消举报
  });
}

// 举报乐谱（收藏旁边的举报按钮）
const reportGoods = () => {
  ElMessageBox.prompt('请说明举报原因，我们将尽快核实处理', '举报乐谱', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入举报原因',
    inputType: 'textarea',
    inputPlaceholder: '请详细描述乐谱存在的问题，如：侵权、内容不当等'
  }).then(({ value }) => {
    // 提交举报到后端
    request.post('/complaint/add', {
      goodsId: data.id,
      goodsName: data.goods.name,
      userId: data.user.id,
      userName: data.user.name,
      content: `【内容举报】乐谱：${data.goods.name}, 作者：${data.goods.userName}, 原因：${value}`,
      status: '待处理',
      type: '内容举报'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('举报提交成功，我们会尽快处理');
      } else {
        ElMessage.error(res.msg || '举报失败，请稍后重试');
      }
    }).catch(error => {
      console.error('提交举报异常:', error);
      ElMessage.error('举报提交失败，请稍后重试');
    });
  }).catch(() => {
    // 用户取消举报
  });
}

// 从评论区弹窗举报评论
const reportCommentFromPopover = (item) => {
  ElMessageBox.prompt('请说明举报原因，我们将尽快核实处理', '举报评论', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入举报原因',
    inputType: 'textarea',
    inputPlaceholder: '请详细描述评论存在的问题，如：不当言论、恶意刷屏等'
  }).then(({ value }) => {
    // 提交举报到后端
    request.post('/complaint/add', {
      goodsId: data.id,
      goodsName: data.goods.name,
      userId: data.user.id,
      userName: data.user.name,
      content: `【评论举报】乐谱：${data.goods.name}, 评论者：${item.userName}, 内容：${item.content}, 原因：${value}`,
      status: '待处理',
      type: '评论举报'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('举报提交成功，我们会尽快处理');
      } else {
        ElMessage.error(res.msg || '举报失败，请稍后重试');
      }
    }).catch(error => {
      console.error('提交举报异常:', error);
      ElMessage.error('举报提交失败，请稍后重试');
    });
  }).catch(() => {
    // 用户取消举报
  });
}

// 从评论区用户悬浮框举报用户
const reportUserFromCommentPopover = (item) => {
  ElMessageBox.prompt('请说明举报原因，我们将尽快核实处理', '举报用户', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入举报原因',
    inputType: 'textarea',
    inputPlaceholder: '请详细描述用户存在的问题，如：发布违规内容、恶意行为等'
  }).then(({ value }) => {
    // 提交举报到后端
    request.post('/complaint/add', {
      goodsId: data.id,
      goodsName: data.goods.name,
      userId: data.user.id,
      userName: data.user.name,
      content: `【用户举报】举报用户：${item.userName}, 乐谱：${data.goods.name}, 原因：${value}`,
      status: '待处理',
      type: '用户举报'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('举报提交成功，我们会尽快处理');
      } else {
        ElMessage.error(res.msg || '举报失败，请稍后重试');
      }
    }).catch(error => {
      console.error('提交举报异常:', error);
      ElMessage.error('举报提交失败，请稍后重试');
    });
  }).catch(() => {
    // 用户取消举报
  });
}

// 举报评论（直接在评论列表中）
const reportComment = (item) => {
  ElMessageBox.prompt('请说明举报原因，我们将尽快核实处理', '举报评论', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入举报原因',
    inputType: 'textarea',
    inputPlaceholder: '请详细描述评论存在的问题，如：不当言论、恶意刷屏等'
  }).then(({ value }) => {
    // 提交举报到后端
    request.post('/complaint/add', {
      goodsId: data.id,
      goodsName: data.goods.name,
      userId: data.user.id,
      userName: data.user.name,
      content: `【评论举报】乐谱：${data.goods.name}, 评论者：${item.userName}, 内容：${item.content}, 原因：${value}`,
      status: '待处理',
      type: '评论举报'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('举报提交成功，我们会尽快处理');
      } else {
        ElMessage.error(res.msg || '举报失败，请稍后重试');
      }
    }).catch(error => {
      console.error('提交举报异常:', error);
      ElMessage.error('举报提交失败，请稍后重试');
    });
  }).catch(() => {
    // 用户取消举报
  });
};

// ========== 改编版本相关方法 ==========

// 加载改编版本列表
const loadAdaptationList = () => {
  if (!data.id) {
    console.warn('乐谱 ID 为空，跳过改编版本加载');
    return;
  }
  
  request.get('/adaptationVersion/selectByGoodsId/' + data.id).then(res => {
    if (res.code === '200') {
      data.adaptationList = res.data || [];
    } else {
      console.error('加载改编版本失败:', res.msg);
      data.adaptationList = [];
    }
  }).catch(error => {
    console.error('加载改编版本异常:', error);
    data.adaptationList = [];
  });
}

// 加载现有改编版本（用于选择父版本）
const loadExistingAdaptations = () => {
  request.get('/adaptationVersion/selectAll', {
    params: {
      goodsId: data.id,
      status: '已通过'
    }
  }).then(res => {
    if (res.code === '200') {
      data.existingAdaptations = res.data || [];
    } else {
      console.error('加载现有改编版本失败:', res.msg);
      data.existingAdaptations = [];
    }
  }).catch(error => {
    console.error('加载现有改编版本异常:', error);
    data.existingAdaptations = [];
  });
}

// 显示创建改编版本对话框
const showCreateAdaptationDialog = () => {
  data.adaptationForm = {};
  loadExistingAdaptations();
  data.adaptationDialogVisible = true;
};

// 图片上传成功
const handleAvatarSuccess = (response) => {
  if (response.code === '200') {
    data.adaptationForm.img = response.data;
  } else {
    ElMessage.error(response.msg);
  }
};

// 文档上传成功
const handleDocumentSuccess = (response) => {
  if (response.code === '200') {
    data.adaptationForm.document = response.data;
  } else {
    ElMessage.error(response.msg);
  }
};

// 上传前验证图片
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/');
  const isLt2M = file.size / 1024 / 1024 < 2;
  if (!isImage) {
    ElMessage.error('只能上传图片文件！');
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB！');
  }
  return isImage && isLt2M;
};

// 上传前验证文档
const beforeDocumentUpload = (file) => {
  const isValidType = file.type.includes('pdf') || file.type.includes('word') || file.type.includes('office');
  const isLt10M = file.size / 1024 / 1024 < 10;
  if (!isValidType) {
    ElMessage.warning('请上传 PDF、Word 或 Office 文档！');
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过 10MB！');
  }
  return isLt10M;
};

// 获取文件名
const getFileName = (url) => {
  if (!url) return '';
  return url.split('/').pop();
};

// 提交改编版本
const submitAdaptation = () => {
  adaptationFormRef.value.validate(valid => {
    if (valid) {
      const adaptationData = {
        ...data.adaptationForm,
        goodsId: data.id,
        goodsName: data.goods.name,
        userId: data.user.id,
        userName: data.user.name,
        userAvatar: data.user.avatar
      };
      
      request.post('/adaptationVersion/add', adaptationData).then(res => {
        if (res.code === '200') {
          ElMessage.success('改编版本创建成功，等待管理员审核');
          // 关闭对话框
          data.adaptationDialogVisible = false;
          // 重新加载列表
          loadAdaptationList();
        } else {
          ElMessage.error(res.msg);
        }
      });
    }
  });
};

// 查看改编版本详情
const viewAdaptationDetail = (item) => {
  // 可以在这里打开一个详情对话框或跳转到详情页
  ElMessageBox.alert(
    `<div style="text-align: left;">
      <h3>${item.versionName}</h3>
      <p><strong>创作者：</strong>${item.userName}</p>
      <p><strong>创作时间：</strong>${formatTime(item.createTime)}</p>
      <p><strong>版本描述：</strong></p>
      <p>${item.description || '无'}</p>
      <p><strong>改编内容：</strong></p>
      <div style="white-space: pre-wrap;">${item.content || '无'}</div>
    </div>`,
    '改编版本详情',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '关闭'
    }
  ).catch(() => {
    // 用户点击取消或关闭对话框时不做任何处理
  });
};

// 下载改编版本文档
const downloadAdaptationDocument = (item) => {
  if (item.document) {
    window.open(item.document, '_blank');
  } else {
    ElMessage.warning('该版本暂无文档');
  }
};

// ========== 通用辅助方法 ==========

// 格式化时间
const formatTime = (time) => {
  if (!time) return '';
  // 处理 Date 对象或时间字符串
  const date = typeof time === 'string' ? new Date(time) : time;
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}`;
};

// 获取状态标签类型
const getStatusType = (status) => {
  if (status === '已通过') {
    return 'success';
  } else if (status === '已拒绝') {
    return 'danger';
  } else {
    return 'warning';
  }
};

// 获取用户头像 - 直接使用后端返回的 userAvatar
const getUserAvatar = (userId) => {
  if (!userId) {
    return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';
  }
  
  // 直接使用后端返回的用户头像
  if (data.goods.userAvatar) {
    return data.goods.userAvatar;
  }
  
  // 如果后端没有返回头像，返回默认头像
  return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';
};

// 获取默认头像
const getDefaultAvatar = () => {
  return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';
};

</script>

<style>
.current-active {
  color: red;
  border-bottom: 2px solid red;
  padding-bottom: 10px
}

.comment-delete-hover {
  color: #ff4444 !important;
  transform: scale(1.05);
  transition: all 0.2s ease;
}

.comment-delete-active {
  animation: shake 0.5s ease-in-out;
  color: #ff4444 !important;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-3px); }
  75% { transform: translateX(3px); }
}
</style>