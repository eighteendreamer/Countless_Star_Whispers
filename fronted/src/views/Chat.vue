<template>
  <div class="app-wrapper">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="navbar-left" @mouseenter="handleUserInfoEnter" @mouseleave="handleUserInfoLeave">
        <img 
          :src="getAvatarUrl(userStore.userInfo?.currentAvatarUrl)" 
          class="user-avatar" 
          alt="用户头像"
          @error="(e) => e.target.src = '/default-avatar.svg'"
        />
        <span class="app-title">{{ userStore.userInfo?.displayName || userStore.userInfo?.username || '用户' }}</span>
        
        <!-- 用户信息下拉框 -->
        <div v-if="showUserInfo" class="user-info-dropdown" @mouseenter="handleUserInfoEnter" @mouseleave="handleUserInfoLeave">
          <div class="user-info-header">
            <img 
              :src="getAvatarUrl(userStore.userInfo?.currentAvatarUrl)" 
              class="dropdown-avatar"
              alt="用户头像"
              @error="(e) => e.target.src = '/default-avatar.svg'"
            />
            <div class="user-details">
              <div class="user-display-name">{{ userStore.userInfo?.displayName || userStore.userInfo?.username }}</div>
              <div class="user-username">@{{ userStore.userInfo?.username }}</div>
            </div>
          </div>
          <div class="user-info-body">
            <div class="info-item">
              <span class="info-label">用户ID</span>
              <span class="info-value">{{ userStore.userInfo?.userId }}</span>
            </div>
            <div class="info-item" v-if="userStore.userInfo?.bio">
              <span class="info-label">个性签名</span>
              <span class="info-value">{{ userStore.userInfo?.bio }}</span>
            </div>
            <div class="info-item" v-if="userStore.userInfo?.birthday">
              <span class="info-label">生日</span>
              <span class="info-value">{{ formatBirthday(userStore.userInfo?.birthday) }}</span>
            </div>
            <div class="info-item" v-if="userStore.userInfo?.gender !== undefined && userStore.userInfo?.gender !== null">
              <span class="info-label">性别</span>
              <span class="info-value">{{ getGenderText(userStore.userInfo?.gender) }}</span>
            </div>
            <div class="info-item" v-if="userStore.userInfo?.country || userStore.userInfo?.province || userStore.userInfo?.region">
              <span class="info-label">地区</span>
              <span class="info-value">{{ getLocationText() }}</span>
            </div>
          </div>
          <div class="user-info-footer">
            <button class="dropdown-btn" @click="handleEditProfile">编辑资料</button>
            <button class="dropdown-btn logout-btn" @click="handleLogout">退出登录</button>
          </div>
        </div>
      </div>
      <div class="navbar-right">
        <!-- 天气组件 -->
        <div class="weather-widget" v-if="weatherData">
          <span class="weather-icon">{{ getWeatherIcon(weatherData.icon) }}</span>
          <span class="weather-temp">{{ weatherData.temp }}°C</span>
          <span class="weather-text">{{ weatherData.text }}</span>
        </div>
        <button class="navbar-btn" @click="showSettings = true" title="设置">⚙️</button>
      </div>
    </div>

    <div class="chat-container">
      <!-- 左侧边栏 -->
      <div class="sidebar">
      <div class="sidebar-header">
        <div class="search-box">
          <input type="text" placeholder="搜索" v-model="searchText" />
        </div>
        <button class="add-btn" @click="handleOpenAddRole" title="添加系统角色">
          <n-icon :size="20">
            <AddOutline />
          </n-icon>
        </button>
      </div>

      <!-- 系统角色列表 -->
      <div class="role-list">
        <div 
          v-for="role in filteredRoles" 
          :key="role.id"
          :class="['role-item', { active: currentRole?.id === role.id }]"
          @click="selectRole(role)"
        >
          <img 
            :src="getAvatarUrl(role.avatarUrl)" 
            class="role-avatar" 
            alt="角色头像"
            @error="(e) => e.target.src = '/default-avatar.svg'"
          />
          <div class="role-info">
            <div class="role-name">{{ role.name }}</div>
            <div class="role-preview">{{ role.lastMessage || '暂无消息' }}</div>
            <div class="role-time">{{ role.lastSessionTime ? formatTime(role.lastSessionTime) : '暂无会话' }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 主聊天区域 -->
    <div class="main-content">
      <div class="chat-header">
        <div class="role-info" v-if="currentRole">
          <div class="role-name">{{ currentRole.name }}</div>
        </div>
      </div>

      <div class="message-container" ref="messageContainer">
        <div 
          v-for="msg in messages" 
          :key="msg.id"
          :class="['message-item', msg.role === 'user' ? 'user-message' : 'ai-message']"
        >
          <div 
            class="msg-avatar-wrapper"
            @mouseenter="msg.role === 'assistant' ? handleRoleAvatarEnter(msg.id) : null"
            @mouseleave="msg.role === 'assistant' ? handleRoleAvatarLeave(msg.id) : null"
          >
            <img :src="msg.avatar" class="msg-avatar" />
            
            <!-- 角色信息下拉框 -->
            <div v-if="msg.role === 'assistant' && showRoleInfo === msg.id && currentRole" class="role-info-dropdown">
              <div class="role-info-header">
                <img 
                  :src="getAvatarUrl(currentRole.avatarUrl)" 
                  class="dropdown-role-avatar"
                  alt="角色头像"
                  @error="(e) => e.target.src = '/default-avatar.svg'"
                />
                <div class="role-details">
                  <div class="role-display-name">{{ currentRole.name }}</div>
                  <div class="role-alias" v-if="currentRole.alias">{{ currentRole.alias }}</div>
                </div>
              </div>
              <div class="role-info-body">
                <div class="info-item" v-if="currentRole.worldview">
                  <span class="info-label">世界观</span>
                  <span class="info-value">{{ currentRole.worldview }}</span>
                </div>
                <div class="info-item" v-if="currentRole.occupation">
                  <span class="info-label">职业</span>
                  <span class="info-value">{{ currentRole.occupation }}</span>
                </div>
              </div>
              <div class="role-info-footer">
                <button class="dropdown-btn edit-role-btn" @click="handleEditRole">编辑角色</button>
              </div>
            </div>
          </div>
          
          <div class="message-content">
            <!-- 如果是AI消息且内容为空，显示loading动画 -->
            <div v-if="msg.role === 'assistant' && !msg.content" class="message-text typing">
              <span class="loading-dots">
                <span>.</span><span>.</span><span>.</span>
              </span>
            </div>
            <div v-else class="message-text">{{ msg.content }}</div>
            <div class="message-time">{{ formatTime(msg.createTime) }}</div>
          </div>
        </div>
        <div v-if="isLoading" class="message-item ai-message">
          <img 
            :src="getAvatarUrl(currentRole?.avatarUrl)" 
            class="msg-avatar" 
            alt="角色头像"
            @error="(e) => e.target.src = '/default-avatar.svg'"
          />
          <div class="message-content">
            <div class="message-text typing">
              <span class="loading-dots">
                <span>.</span><span>.</span><span>.</span>
              </span>
              正在输入...
            </div>
          </div>
        </div>
      </div>

      <div class="input-area">
        <div class="input-container">
          <div class="input-toolbar">
            <button class="toolbar-btn" title="表情">😊</button>
            <button class="toolbar-btn" title="剪刀">✂️</button>
            <button class="toolbar-btn" title="视频">📹</button>
            <button class="toolbar-btn" title="图片">🖼️</button>
            <button class="toolbar-btn" title="截图">📷</button>
            <button class="toolbar-btn" title="文件夹">📁</button>
            <button class="toolbar-btn" title="语音">🎤</button>
          </div>
          <div class="input-wrapper">
            <textarea 
              v-model="inputText" 
              placeholder="请输入消息..."
              @keydown.enter.exact.prevent="sendMessage"
              rows="3"
            ></textarea>
            <button class="send-btn" @click="sendMessage" :disabled="!inputText.trim()">
              发送
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加/编辑系统角色 -->
    <div v-if="showAddRole" class="modal-overlay" @click="showAddRole = false">
      <div class="add-role-modal" @click.stop>
        <div class="modal-header">
          <h3>{{ isEditMode ? '编辑系统角色' : '添加系统角色' }}</h3>
          <button class="close-btn" @click="showAddRole = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-section">
            <h4 class="section-title">基本信息</h4>
            <div class="form-row">
              <div class="form-group">
                <label><span class="required">*</span> 角色名称</label>
                <input v-model="newRole.name" type="text" placeholder="请输入角色名称" class="form-input" />
              </div>
              <div class="form-group">
                <label>角色别名</label>
                <input v-model="newRole.alias" type="text" placeholder="请输入角色别名" class="form-input" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>性别</label>
                <select v-model="newRole.gender" class="form-select">
                  <option value="">请选择</option>
                  <option value="male">男</option>
                  <option value="female">女</option>
                  <option value="other">其他</option>
                </select>
              </div>
              <div class="form-group">
                <label>年龄</label>
                <input v-model.number="newRole.age" type="number" placeholder="请输入年龄" class="form-input" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>生日</label>
                <input v-model="newRole.birthday" type="text" placeholder="例如：4月18日" class="form-input" />
              </div>
              <div class="form-group">
                <label>身高(cm)</label>
                <input v-model.number="newRole.heightCm" type="number" placeholder="请输入身高" class="form-input" />
              </div>
            </div>
            <div class="form-group">
              <label>头像</label>
              <div class="avatar-upload-container">
                <div class="avatar-preview">
                  <img 
                    :src="getAvatarUrl(newRole.avatarUrl)" 
                    alt="头像预览"
                    @error="(e) => e.target.src = '/default-avatar.svg'"
                  />
                </div>
                <div class="avatar-upload-actions">
                  <input 
                    type="file" 
                    ref="roleAvatarInput"
                    accept="image/*"
                    @change="handleRoleAvatarChange"
                    style="display: none"
                  />
                  <button type="button" class="upload-btn" @click="$refs.roleAvatarInput.click()">
                    选择图片
                  </button>
                  <div class="form-hint">支持 JPG、PNG、GIF、WEBP 格式，最大 20MB</div>
                </div>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>职业</label>
                <input v-model="newRole.occupation" type="text" placeholder="请输入职业" class="form-input" />
              </div>
              <div class="form-group">
                <label>声线来源</label>
                <input v-model="newRole.voiceActor" type="text" placeholder="例如：声优名称" class="form-input" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>代表色</label>
                <input v-model="newRole.representColor" type="text" placeholder="例如：红黑色" class="form-input" />
              </div>
              <div class="form-group">
                <label>象征动物</label>
                <input v-model="newRole.representAnimal" type="text" placeholder="例如：乌鸦" class="form-input" />
              </div>
            </div>
          </div>

          <div class="form-section">
            <h4 class="section-title">角色设定</h4>
            <div class="form-group">
              <label>外貌描述</label>
              <textarea v-model="newRole.appearance" rows="3" placeholder="描述角色的外貌特征..." class="form-textarea"></textarea>
            </div>
            <div class="form-group">
              <label>性格特点</label>
              <textarea v-model="newRole.personality" rows="3" placeholder="描述角色的性格特点，例如：温柔体贴、善解人意..." class="form-textarea"></textarea>
            </div>
            <div class="form-group">
              <label>世界观与地点</label>
              <textarea v-model="newRole.worldview" rows="2" placeholder="角色所属的世界观与活动地点..." class="form-textarea"></textarea>
            </div>
            <div class="form-group">
              <label>背景故事</label>
              <textarea v-model="newRole.backgroundStory" rows="4" placeholder="角色的背景故事..." class="form-textarea"></textarea>
            </div>
            <div class="form-group">
              <label>技能与能力</label>
              <textarea v-model="newRole.skills" rows="2" placeholder="角色的技能与能力..." class="form-textarea"></textarea>
            </div>
            <div class="form-group">
              <label>饮食偏好与禁忌</label>
              <textarea v-model="newRole.preferences" rows="2" placeholder="角色的饮食偏好与禁忌..." class="form-textarea"></textarea>
            </div>
            <div class="form-group">
              <label>语气风格</label>
              <input v-model="newRole.toneStyle" type="text" placeholder="例如：温柔、冷静、活泼、幽默等" class="form-input" />
            </div>
          </div>

          <div class="form-section">
            <h4 class="section-title">好感度设置</h4>
            <div class="form-row">
              <div class="form-group">
                <label>初始好感度</label>
                <input v-model.number="newRole.affinityInitial" type="number" placeholder="例如：30" class="form-input" />
              </div>
              <div class="form-group">
                <label>友好阶段</label>
                <input v-model.number="newRole.affinityFriendly" type="number" placeholder="例如：60" class="form-input" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>心动阶段</label>
                <input v-model.number="newRole.affinityRomantic" type="number" placeholder="例如：80" class="form-input" />
              </div>
              <div class="form-group">
                <label>热恋阈值</label>
                <input v-model.number="newRole.affinityLove" type="number" placeholder="例如：95" class="form-input" />
              </div>
            </div>
            <div class="form-group">
              <label>满羁绊值</label>
              <input v-model.number="newRole.affinityMax" type="number" placeholder="例如：100" class="form-input" />
            </div>
          </div>

          <div class="form-section">
            <h4 class="section-title">AI配置</h4>
            <div class="form-group">
              <label>系统提示词</label>
              <textarea v-model="newRole.systemPrompt" rows="5" placeholder="输入给AI的系统提示词，定义角色的行为和回复风格..." class="form-textarea"></textarea>
              <div class="form-hint">提示：系统提示词将影响AI的回复风格和内容</div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="modal-btn cancel-btn" @click="showAddRole = false">取消</button>
          <button class="modal-btn primary-btn" @click="handleSaveRole">{{ isEditMode ? '保存修改' : '确定添加' }}</button>
        </div>
      </div>
    </div>

    <!-- 编辑资料弹窗 -->
    <div v-if="showEditProfile" class="modal-overlay" @click="showEditProfile = false">
      <div class="edit-profile-modal" @click.stop>
        <div class="modal-header">
          <h3>编辑资料</h3>
          <button class="close-btn" @click="showEditProfile = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-section">
            <h4 class="section-title">基本信息</h4>
            <div class="form-row">
              <div class="form-group">
                <label>用户名</label>
                <input v-model="editProfile.username" type="text" disabled class="form-input" />
                <div class="form-hint">用户名不可修改</div>
              </div>
              <div class="form-group">
                <label>显示昵称</label>
                <input v-model="editProfile.displayName" type="text" placeholder="请输入显示昵称" class="form-input" />
              </div>
            </div>
            <div class="form-group">
              <label>邮箱</label>
              <input v-model="editProfile.email" type="email" placeholder="请输入邮箱" class="form-input" />
            </div>
            <div class="form-group">
              <label>头像</label>
              <div class="avatar-upload-container">
                <div class="avatar-preview">
                  <img 
                    :src="getAvatarUrl(editProfile.currentAvatarUrl)" 
                    alt="头像预览"
                    @error="(e) => e.target.src = '/default-avatar.svg'"
                  />
                </div>
                <div class="avatar-upload-actions">
                  <input 
                    type="file" 
                    ref="profileAvatarInput"
                    accept="image/*"
                    @change="handleProfileAvatarChange"
                    style="display: none"
                  />
                  <button type="button" class="upload-btn" @click="$refs.profileAvatarInput.click()">
                    选择图片
                  </button>
                  <div class="form-hint">支持 JPG、PNG、GIF、WEBP 格式，最大 20MB</div>
                </div>
              </div>
            </div>
            <div class="form-group">
              <label>个性签名</label>
              <textarea v-model="editProfile.bio" rows="2" placeholder="写点什么介绍一下自己..." class="form-textarea"></textarea>
            </div>
          </div>

          <div class="form-section">
            <h4 class="section-title">个人信息</h4>
            <div class="form-row">
              <div class="form-group">
                <label>生日</label>
                <input v-model="editProfile.birthday" type="date" class="form-input" />
              </div>
              <div class="form-group">
                <label>性别</label>
                <select v-model.number="editProfile.gender" class="form-select">
                  <option :value="0">保密</option>
                  <option :value="1">男</option>
                  <option :value="2">女</option>
                </select>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>国家</label>
                <input v-model="editProfile.country" type="text" placeholder="请输入国家" class="form-input" />
              </div>
              <div class="form-group">
                <label>省份/州</label>
                <input v-model="editProfile.province" type="text" placeholder="请输入省份" class="form-input" />
              </div>
            </div>
            <div class="form-group">
              <label>城市/地区</label>
              <input v-model="editProfile.region" type="text" placeholder="请输入城市" class="form-input" />
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="modal-btn cancel-btn" @click="showEditProfile = false">取消</button>
          <button class="modal-btn primary-btn" @click="handleSaveProfile">保存</button>
        </div>
      </div>
    </div>

    <!-- 设置弹窗 -->
    <div v-if="showSettings" class="modal-overlay" @click="showSettings = false">
      <div class="settings-modal" @click.stop>
        <div class="modal-header">
          <h3>设置</h3>
          <button class="close-btn" @click="showSettings = false">✕</button>
        </div>
        <div class="settings-container">
          <!-- 左侧分类导航 -->
          <div class="settings-sidebar">
            <div 
              :class="['settings-tab', { active: activeSettingsTab === 'theme' }]"
              @click="activeSettingsTab = 'theme'"
            >
              主题设置
            </div>
            <div 
              :class="['settings-tab', { active: activeSettingsTab === 'system' }]"
              @click="activeSettingsTab = 'system'"
            >
              系统设置
            </div>
          </div>

          <!-- 右侧设置内容 -->
          <div class="settings-content">
            <!-- 主题设置内容 -->
            <div v-show="activeSettingsTab === 'theme'" class="settings-panel">
          <div class="settings-panel-section">
            
            <!-- 全局背景设置 -->
            <div class="form-group">
              <label>全局背景图</label>
              <div class="form-hint" style="margin-bottom: 8px;">应用于除登录页外的所有页面</div>
              <div class="background-upload-container">
                <div class="background-preview" :style="getChatBackgroundStyle()">
                  <span v-if="!settings.chatBackgroundUrl" class="preview-placeholder">预览</span>
                </div>
                <div class="background-upload-actions">
                  <input 
                    type="file" 
                    ref="chatBackgroundInput"
                    accept="image/*"
                    @change="handleChatBackgroundChange"
                    style="display: none"
                  />
                  <button type="button" class="upload-btn" @click="$refs.chatBackgroundInput.click()">
                    选择图片
                  </button>
                  <button type="button" class="upload-btn clear-btn" @click="settings.chatBackgroundUrl = ''" v-if="settings.chatBackgroundUrl">
                    清除
                  </button>
                  <div class="form-hint">支持 JPG、PNG、GIF、WEBP 格式，最大 20MB</div>
                </div>
              </div>
              <div class="opacity-control">
                <label>透明度: {{ settings.chatBackgroundOpacity }}%</label>
                <input 
                  type="range" 
                  v-model.number="settings.chatBackgroundOpacity" 
                  min="0" 
                  max="100" 
                  class="opacity-slider"
                />
              </div>
            </div>

            <!-- 主题色设置 -->
            <div class="form-group">
              <label>主题色</label>
              <div class="color-picker-container">
                <input 
                  type="color" 
                  v-model="settings.themeColor" 
                  class="color-picker"
                />
                <input 
                  type="text" 
                  v-model="settings.themeColor" 
                  placeholder="#667eea" 
                  class="color-input"
                />
                <button type="button" class="upload-btn" @click="settings.themeColor = '#667eea'">
                  重置
                </button>
              </div>
              <div class="form-hint">选择您喜欢的主题色，将应用到按钮、链接等元素</div>
            </div>

            <!-- 输入框透明度 -->
            <div class="form-group">
              <label>输入框透明度</label>
              <div class="opacity-control">
                <label>透明度: {{ settings.inputOpacity }}%</label>
                <input 
                  type="range" 
                  v-model.number="settings.inputOpacity" 
                  min="0" 
                  max="100" 
                  class="opacity-slider"
                />
              </div>
              <div class="form-hint">调节输入框的透明度，让背景图更明显</div>
            </div>

            <!-- AI消息框透明度 -->
            <div class="form-group">
              <label>AI消息框透明度</label>
              <div class="opacity-control">
                <label>透明度: {{ settings.aiMessageOpacity }}%</label>
                <input 
                  type="range" 
                  v-model.number="settings.aiMessageOpacity" 
                  min="0" 
                  max="100" 
                  class="opacity-slider"
                />
              </div>
              <div class="form-hint">调节AI回复消息框的透明度</div>
            </div>

            <!-- 用户消息框透明度 -->
            <div class="form-group">
              <label>用户消息框透明度</label>
              <div class="opacity-control">
                <label>透明度: {{ settings.userMessageOpacity }}%</label>
                <input 
                  type="range" 
                  v-model.number="settings.userMessageOpacity" 
                  min="0" 
                  max="100" 
                  class="opacity-slider"
                />
              </div>
              <div class="form-hint">调节用户发送消息框的透明度</div>
            </div>

              <!-- 主题设置保存按钮 -->
              <div class="settings-actions">
                <button class="settings-action-btn cancel-btn" @click="showSettings = false">
                  <span class="btn-icon">✕</span>
                  <span class="btn-text">取消</span>
                </button>
                <button class="settings-action-btn save-btn" @click="handleSaveSettings">
                  <span class="btn-icon">✓</span>
                  <span class="btn-text">保存设置</span>
                </button>
              </div>
              </div>
            </div>

            <!-- 系统设置内容 -->
            <div v-show="activeSettingsTab === 'system'" class="settings-panel">
              <div class="settings-panel-section">
            
            <!-- 账号信息 -->
            <div class="form-group">
              <label>当前账号</label>
              <div class="account-info">
                <div class="account-detail">
                  <span class="account-label">用户名：</span>
                  <span class="account-value">{{ userStore.userInfo?.username }}</span>
                </div>
                <div class="account-detail">
                  <span class="account-label">显示名称：</span>
                  <span class="account-value">{{ userStore.userInfo?.displayName || '未设置' }}</span>
                </div>
                <div class="account-detail">
                  <span class="account-label">邮箱：</span>
                  <span class="account-value">{{ userStore.userInfo?.email || '未设置' }}</span>
                </div>
              </div>
            </div>

            <!-- 系统操作 -->
            <div class="form-group">
              <label>系统操作</label>
              <div class="system-actions">
                <button type="button" class="system-btn edit-profile-btn" @click="handleEditProfileFromSettings">
                  <span class="btn-icon">👤</span>
                  <span class="btn-text">编辑个人资料</span>
                </button>
                <button type="button" class="system-btn logout-btn" @click="handleLogoutFromSettings">
                  <span class="btn-icon">🚪</span>
                  <span class="btn-text">退出登录</span>
                </button>
              </div>
            </div>

            <!-- 版本信息 -->
            <div class="form-group">
              <label>版本信息</label>
              <div class="version-info">
                <div class="version-item">
                  <span class="version-label">应用版本：</span>
                  <span class="version-value">v1.0.0</span>
                </div>
                <div class="version-item">
                  <span class="version-label">最后登录：</span>
                  <span class="version-value">{{ formatLastLogin(userStore.userInfo?.lastLoginAt) }}</span>
                </div>
              </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    </div>
  </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useChatStore } from '@/stores/chat'
import request from '@/utils/request'
import { NIcon, useMessage, useDialog } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'

const message = useMessage()
const dialog = useDialog()

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

const searchText = ref('')
const inputText = ref('')
const isLoading = ref(false)
const showAddRole = ref(false)
const showEditProfile = ref(false)
const showUserInfo = ref(false)
const showRoleInfo = ref(null)
const showSettings = ref(false)
const activeSettingsTab = ref('theme')
const isEditMode = ref(false)
const editingRoleId = ref(null)
const messageContainer = ref(null)
const userInfoTimer = ref(null)
const userInfoCloseTimer = ref(null)
const roleInfoTimer = ref(null)
const roleInfoCloseTimer = ref(null)
const weatherData = ref(null)

const settings = ref({
  chatBackgroundUrl: '',
  chatBackgroundOpacity: 80,
  themeColor: '#667eea',
  inputOpacity: 85,
  aiMessageOpacity: 85,
  userMessageOpacity: 90
})

const newRole = ref({
  name: '',
  alias: '',
  gender: '',
  age: null,
  birthday: '',
  heightCm: null,
  avatarUrl: '',
  appearance: '',
  personality: '',
  worldview: '',
  backgroundStory: '',
  representColor: '',
  representAnimal: '',
  occupation: '',
  skills: '',
  preferences: '',
  voiceActor: '',
  toneStyle: '',
  affinityInitial: null,
  affinityFriendly: null,
  affinityRomantic: null,
  affinityLove: null,
  affinityMax: null,
  systemPrompt: ''
})

const editProfile = ref({
  username: '',
  email: '',
  displayName: '',
  currentAvatarUrl: '',
  bio: '',
  birthday: '',
  gender: 0,
  country: '',
  province: '',
  region: ''
})

const currentSession = ref(null)
const messages = ref([])
const roles = ref([])
const currentRole = ref(null)



// 获取完整的头像URL
const getAvatarUrl = (relativePath) => {
  if (!relativePath) return '/default-avatar.svg'
  // 如果是完整URL（http/https开头）或Base64，直接返回
  if (relativePath.startsWith('http') || relativePath.startsWith('data:')) {
    return relativePath
  }
  // 如果是相对路径，使用代理路径（Vite会自动转发到后端）
  // 确保路径以 / 开头
  return relativePath.startsWith('/') ? relativePath : `/${relativePath}`
}

const filteredRoles = computed(() => {
  if (!searchText.value) return roles.value
  return roles.value.filter(r => {
    return r.name.includes(searchText.value) ||
           (r.alias && r.alias.includes(searchText.value)) ||
           (r.personality && r.personality.includes(searchText.value))
  })
})

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  return `${date.getMonth() + 1}/${date.getDate()}`
}

const loadRoles = async () => {
  try {
    console.log('开始加载角色列表...')
    const res = await request.get('/roles/public/with-time')
    console.log('角色列表响应:', res)

    const rolesData = res.data || []
    console.log('获取到角色数量:', rolesData.length)

    // 将displayTime映射为lastSessionTime以保持兼容
    roles.value = rolesData.map(role => ({
      ...role,
      lastSessionTime: role.displayTime
    }))

    console.log('角色列表已更新:', roles.value)

    // 自动选择第一个角色（仅在初次加载时）
    if (roles.value.length > 0 && !currentRole.value) {
      console.log('自动选择第一个角色')
      await selectRole(roles.value[0])
    }
  } catch (error) {
    console.error('加载角色失败:', error)
  }
}





const selectRole = async (role) => {
  // 先获取完整的角色详情
  try {
    const roleDetailRes = await request.get(`/roles/${role.id}`)
    if (roleDetailRes.code === 0 && roleDetailRes.data) {
      currentRole.value = roleDetailRes.data
    } else {
      currentRole.value = role
    }
  } catch (error) {
    console.error('获取角色详情失败:', error)
    currentRole.value = role
  }

  // 查询该角色的最新会话
  try {
    const sessionRes = await request.get(`/sessions/role/${role.id}/latest`)

    if (sessionRes.code === 0 && sessionRes.data) {
      // 已存在会话，加载消息
      currentSession.value = sessionRes.data
      const messagesRes = await request.get(`/messages/session/${sessionRes.data.id}`)
      const messageList = messagesRes.data || []

      messages.value = messageList.map(msg => ({
        id: msg.id,
        role: msg.senderType,
        content: msg.senderType === 'assistant' ? processMarkdownToParentheses(msg.content) : msg.content,
        avatar: getAvatarUrl(msg.senderType === 'user' ? userStore.userInfo.currentAvatarUrl : currentRole.value?.avatarUrl),
        createTime: msg.createdAt
      }))
    } else {
      // 不存在会话，创建新会话
      const createRes = await request.post('/sessions', null, {
        params: {
          roleId: role.id,
          title: `与${role.name}的对话`
        }
      })
      if (createRes.code === 0 && createRes.data) {
        currentSession.value = createRes.data
        messages.value = []
      }
    }

    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error('选择角色失败:', error)
    // 如果出错，尝试创建新会话
    try {
      const createRes = await request.post('/sessions', null, {
        params: {
          roleId: role.id,
          title: `与${role.name}的对话`
        }
      })
      if (createRes.code === 0 && createRes.data) {
        currentSession.value = createRes.data
        messages.value = []
      }
    } catch (createError) {
      console.error('创建会话失败:', createError)
    }
  }
}

const sendMessage = async () => {
  if (!inputText.value.trim() || !currentSession.value) {
    console.log('无法发送消息:', { hasInput: !!inputText.value.trim(), hasSession: !!currentSession.value })
    return
  }

  const userMessage = {
    id: Date.now(),
    role: 'user',
    content: inputText.value,
    avatar: getAvatarUrl(userStore.userInfo.currentAvatarUrl),
    createTime: new Date().toISOString()
  }

  messages.value.push(userMessage)
  const messageContent = inputText.value
  inputText.value = ''

  await nextTick()
  scrollToBottom()

  // 不使用 isLoading，直接创建空的 AI 消息显示加载状态
  let aiMessage = {
    id: Date.now() + 1,
    role: 'assistant',
    content: '',
    avatar: getAvatarUrl(currentRole.value.avatarUrl),
    createTime: new Date().toISOString()
  }

  messages.value.push(aiMessage)
  await nextTick()
  scrollToBottom()

  try {
    // Build SSE URL with proper parameters (including token since EventSource doesn't support headers)
    const token = userStore.token
    const url = `/api/messages/send-stream?sessionId=${currentSession.value.id}&content=${encodeURIComponent(messageContent)}&token=${token}`

    console.log('开始SSE连接:', url)
    const eventSource = new EventSource(url)

    let hasReceivedData = false

    // 用于存储接收到的原始内容
    let receivedContent = ''
    
    // 监听所有消息事件（默认的message事件）
    eventSource.onmessage = (event) => {
      console.log('收到SSE消息:', event)

      // 解析事件ID和数据
      const eventId = event.lastEventId || 'message'
      const data = event.data

      console.log('事件ID:', eventId, '数据:', data)

      if (eventId === 'data' || eventId === 'message') {
        // 接收数据块（原始内容）
        hasReceivedData = true
        console.log('收到数据块:', data)
        receivedContent += data
        
        // 处理内容：替换 * 和 ** 为 （）并移除空行
        const processedContent = processMarkdownToParentheses(receivedContent)
        
        // 显示处理后的内容
        aiMessage.content = processedContent
        console.log('累积内容:', receivedContent, '处理后:', processedContent)
        scrollToBottom()
      } else if (eventId === 'done' || data === '完成') {
        // 完成
        console.log('SSE完成，最终消息内容:', aiMessage.content)
        eventSource.close()
        // 重新加载角色列表以更新时间
        loadRoles()
      } else if (eventId === 'error') {
        // 错误
        console.error('SSE错误:', data)
        eventSource.close()
        if (!hasReceivedData) {
          // 如果没有收到任何数据，移除空的 AI 消息
          const index = messages.value.findIndex(m => m.id === aiMessage.id)
          if (index !== -1) {
            messages.value.splice(index, 1)
          }
        }
      }
    }

    eventSource.onerror = (error) => {
      console.error('EventSource failed:', error)
      eventSource.close()
      if (!hasReceivedData) {
        // 如果没有收到任何数据，移除空的 AI 消息
        const index = messages.value.findIndex(m => m.id === aiMessage.id)
        if (index !== -1) {
          messages.value.splice(index, 1)
        }
        message.error('消息发送失败，请重试')
      }
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    // 移除空的 AI 消息
    const index = messages.value.findIndex(m => m.id === aiMessage.id)
    if (index !== -1) {
      messages.value.splice(index, 1)
    }
    message.error('消息发送失败，请重试')
  }
}

const scrollToBottom = () => {
  if (messageContainer.value) {
    messageContainer.value.scrollTop = messageContainer.value.scrollHeight
  }
}

// 处理Markdown格式：将 * 和 ** 替换为 （）并移除空行
const processMarkdownToParentheses = (text) => {
  if (!text) return text
  
  // 先替换 ** 为临时标记（避免与单个 * 冲突）
  let processed = text.replace(/\*\*/g, '##DOUBLE_STAR##')
  
  // 替换单个 * 为 （）- 成对替换
  let result = ''
  let singleStarCount = 0
  for (let i = 0; i < processed.length; i++) {
    const char = processed[i]
    if (char === '*') {
      singleStarCount++
      result += singleStarCount % 2 === 1 ? '（' : '）'
    } else {
      result += char
    }
  }
  
  // 替换 ** 的临时标记为 （）- 成对替换
  let finalResult = ''
  let doubleStarCount = 0
  let i = 0
  while (i < result.length) {
    if (i <= result.length - 16 && result.substring(i, i + 16) === '##DOUBLE_STAR##') {
      doubleStarCount++
      finalResult += doubleStarCount % 2 === 1 ? '（' : '）'
      i += 16
    } else {
      finalResult += result[i]
      i++
    }
  }
  
  // 移除连续的换行符（空行）
  finalResult = finalResult.replace(/(\r?\n){2,}/g, '\n')
  
  return finalResult
}



const handleUserInfoEnter = () => {
  // 清除关闭定时器（如果正在等待关闭）
  if (userInfoCloseTimer.value) {
    clearTimeout(userInfoCloseTimer.value)
    userInfoCloseTimer.value = null
  }

  // 清除打开定时器
  if (userInfoTimer.value) {
    clearTimeout(userInfoTimer.value)
  }

  // 如果已经打开，不需要重新设置定时器
  if (showUserInfo.value) {
    return
  }

  // 设置1秒延迟打开
  userInfoTimer.value = setTimeout(() => {
    showUserInfo.value = true
  }, 1000)
}

const handleUserInfoLeave = () => {
  // 清除打开定时器
  if (userInfoTimer.value) {
    clearTimeout(userInfoTimer.value)
    userInfoTimer.value = null
  }

  // 如果下拉框已打开，设置1秒延迟关闭
  if (showUserInfo.value) {
    userInfoCloseTimer.value = setTimeout(() => {
      showUserInfo.value = false
    }, 1000)
  }
}

const handleRoleAvatarEnter = (msgId) => {
  // 清除关闭定时器
  if (roleInfoCloseTimer.value) {
    clearTimeout(roleInfoCloseTimer.value)
    roleInfoCloseTimer.value = null
  }

  // 清除打开定时器
  if (roleInfoTimer.value) {
    clearTimeout(roleInfoTimer.value)
  }

  // 如果已经打开，不需要重新设置定时器
  if (showRoleInfo.value === msgId) {
    return
  }

  // 设置1秒延迟打开
  roleInfoTimer.value = setTimeout(() => {
    showRoleInfo.value = msgId
  }, 1000)
}

const handleRoleAvatarLeave = (msgId) => {
  // 清除打开定时器
  if (roleInfoTimer.value) {
    clearTimeout(roleInfoTimer.value)
    roleInfoTimer.value = null
  }

  // 如果下拉框已打开，设置1秒延迟关闭
  if (showRoleInfo.value === msgId) {
    roleInfoCloseTimer.value = setTimeout(() => {
      showRoleInfo.value = null
    }, 1000)
  }
}

const handleOpenAddRole = () => {
  // 重置为添加模式
  isEditMode.value = false
  editingRoleId.value = null

  // 重置表单
  newRole.value = {
    name: '',
    alias: '',
    gender: '',
    age: null,
    birthday: '',
    heightCm: null,
    avatarUrl: '',
    appearance: '',
    personality: '',
    worldview: '',
    backgroundStory: '',
    representColor: '',
    representAnimal: '',
    occupation: '',
    skills: '',
    preferences: '',
    voiceActor: '',
    toneStyle: '',
    affinityInitial: null,
    affinityFriendly: null,
    affinityRomantic: null,
    affinityLove: null,
    affinityMax: null,
    systemPrompt: ''
  }

  // 打开弹窗
  showAddRole.value = true
}

const handleEditRole = () => {
  // 关闭角色信息下拉框
  showRoleInfo.value = null

  // 设置为编辑模式
  isEditMode.value = true
  editingRoleId.value = currentRole.value.id

  // 填充当前角色信息到表单
  newRole.value = {
    name: currentRole.value.name || '',
    alias: currentRole.value.alias || '',
    gender: currentRole.value.gender || '',
    age: currentRole.value.age || null,
    birthday: currentRole.value.birthday || '',
    heightCm: currentRole.value.heightCm || null,
    avatarUrl: currentRole.value.avatarUrl || '',
    appearance: currentRole.value.appearance || '',
    personality: currentRole.value.personality || '',
    worldview: currentRole.value.worldview || '',
    backgroundStory: currentRole.value.backgroundStory || '',
    representColor: currentRole.value.representColor || '',
    representAnimal: currentRole.value.representAnimal || '',
    occupation: currentRole.value.occupation || '',
    skills: currentRole.value.skills || '',
    preferences: currentRole.value.preferences || '',
    voiceActor: currentRole.value.voiceActor || '',
    toneStyle: currentRole.value.toneStyle || '',
    affinityInitial: currentRole.value.affinityInitial || null,
    affinityFriendly: currentRole.value.affinityFriendly || null,
    affinityRomantic: currentRole.value.affinityRomantic || null,
    affinityLove: currentRole.value.affinityLove || null,
    affinityMax: currentRole.value.affinityMax || null,
    systemPrompt: currentRole.value.systemPrompt || ''
  }

  // 打开弹窗
  showAddRole.value = true
}

const formatBirthday = (birthday) => {
  if (!birthday) return ''
  const date = new Date(birthday)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

const getGenderText = (gender) => {
  const genderMap = {
    0: '保密',
    1: '男',
    2: '女'
  }
  return genderMap[gender] || '保密'
}

const getLocationText = () => {
  const parts = []
  if (userStore.userInfo?.country) parts.push(userStore.userInfo.country)
  if (userStore.userInfo?.province) parts.push(userStore.userInfo.province)
  if (userStore.userInfo?.region) parts.push(userStore.userInfo.region)
  return parts.join(' · ') || '未设置'
}

const handleEditProfile = () => {
  showUserInfo.value = false
  // 填充当前用户信息到编辑表单
  editProfile.value = {
    username: userStore.userInfo?.username || '',
    email: userStore.userInfo?.email || '',
    displayName: userStore.userInfo?.displayName || '',
    currentAvatarUrl: userStore.userInfo?.currentAvatarUrl || '',
    bio: userStore.userInfo?.bio || '',
    birthday: userStore.userInfo?.birthday || '',
    gender: userStore.userInfo?.gender ?? 0,
    country: userStore.userInfo?.country || '',
    province: userStore.userInfo?.province || '',
    region: userStore.userInfo?.region || ''
  }
  showEditProfile.value = true
}

const handleProfileAvatarChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    message.warning('请选择图片文件')
    return
  }

  // 验证文件大小（限制20MB）
  if (file.size > 20 * 1024 * 1024) {
    message.warning('图片大小不能超过20MB')
    return
  }

  try {
    // 先显示预览（使用本地URL）
    const reader = new FileReader()
    reader.onload = (e) => {
      editProfile.value.currentAvatarUrl = e.target.result
    }
    reader.readAsDataURL(file)

    // 上传到服务器
    const formData = new FormData()
    formData.append('file', file)

    const res = await request.post('/upload/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (res.code === 0 && res.data) {
      // 使用服务器返回的相对路径
      editProfile.value.currentAvatarUrl = res.data.relativePath
      console.log('头像上传成功:', res.data)
      message.success('头像上传成功')
    } else {
      message.error('上传失败: ' + (res.message || '未知错误'))
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    message.error('头像上传失败，请重试')
  }
}

const handleRoleAvatarChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    message.warning('请选择图片文件')
    return
  }

  // 验证文件大小（限制20MB）
  if (file.size > 20 * 1024 * 1024) {
    message.warning('图片大小不能超过20MB')
    return
  }

  try {
    // 先显示预览（使用本地URL）
    const reader = new FileReader()
    reader.onload = (e) => {
      newRole.value.avatarUrl = e.target.result
    }
    reader.readAsDataURL(file)

    // 上传到服务器
    const formData = new FormData()
    formData.append('file', file)

    const res = await request.post('/upload/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (res.code === 0 && res.data) {
      // 使用服务器返回的相对路径
      newRole.value.avatarUrl = res.data.relativePath
      console.log('头像上传成功:', res.data)
      message.success('头像上传成功')
    } else {
      message.error('上传失败: ' + (res.message || '未知错误'))
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    message.error('头像上传失败，请重试')
  }
}

const handleSaveProfile = async () => {
  try {
    const profileData = {
      email: editProfile.value.email || null,
      displayName: editProfile.value.displayName || '',
      currentAvatarUrl: editProfile.value.currentAvatarUrl || null,
      bio: editProfile.value.bio || null,
      birthday: editProfile.value.birthday || null,
      gender: editProfile.value.gender,
      country: editProfile.value.country || null,
      province: editProfile.value.province || null,
      region: editProfile.value.region || null
    }

    const res = await request.put('/auth/me', profileData)
    if (res.code === 0) {
      message.success('资料更新成功')
      showEditProfile.value = false
      // 重新加载用户信息
      await loadUserInfo()
    } else {
      message.error(res.message || '更新失败')
    }
  } catch (error) {
    console.error('更新资料失败:', error)
    message.error('更新资料失败，请重试')
  }
}

const loadUserInfo = async () => {
  try {
    const res = await request.get('/auth/me')
    if (res.code === 0 && res.data) {
      userStore.setUserInfo(res.data)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const handleSaveRole = async () => {
  // 验证必填字段
  if (!newRole.value.name) {
    message.warning('请输入角色名称')
    return
  }

  try {
    const roleData = {
      name: newRole.value.name,
      alias: newRole.value.alias || null,
      gender: newRole.value.gender || null,
      age: newRole.value.age || null,
      birthday: newRole.value.birthday || null,
      heightCm: newRole.value.heightCm || null,
      avatarUrl: newRole.value.avatarUrl || null,
      appearance: newRole.value.appearance || null,
      personality: newRole.value.personality || null,
      worldview: newRole.value.worldview || null,
      backgroundStory: newRole.value.backgroundStory || null,
      representColor: newRole.value.representColor || null,
      representAnimal: newRole.value.representAnimal || null,
      occupation: newRole.value.occupation || null,
      skills: newRole.value.skills || null,
      preferences: newRole.value.preferences || null,
      voiceActor: newRole.value.voiceActor || null,
      toneStyle: newRole.value.toneStyle || null,
      affinityInitial: newRole.value.affinityInitial || null,
      affinityFriendly: newRole.value.affinityFriendly || null,
      affinityRomantic: newRole.value.affinityRomantic || null,
      affinityLove: newRole.value.affinityLove || null,
      affinityMax: newRole.value.affinityMax || null,
      systemPrompt: newRole.value.systemPrompt || null,
      visibility: 'public'
    }

    let res
    if (isEditMode.value && editingRoleId.value) {
      // 编辑模式：使用PUT请求更新角色
      res = await request.put(`/roles/${editingRoleId.value}`, roleData)
      if (res.code === 0) {
        console.log('角色更新成功:', res.data)

        // 更新角色列表中的数据
        const index = roles.value.findIndex(r => r.id === editingRoleId.value)
        if (index !== -1) {
          roles.value[index] = {
            ...roles.value[index],
            name: roleData.name,
            alias: roleData.alias,
            avatarUrl: roleData.avatarUrl,
            personality: roleData.personality
          }
        }

        // 如果正在编辑当前选中的角色，重新加载角色详情
        if (currentRole.value?.id === editingRoleId.value) {
          await selectRole({ id: editingRoleId.value })
        }

        message.success('角色更新成功')
      }
    } else {
      // 添加模式：使用POST请求创建角色
      res = await request.post('/roles', roleData)
      if (res.code === 0 && res.data) {
        console.log('角色创建成功:', res.data)

        // 立即将新角色添加到列表顶部（临时显示）
        const tempRole = {
          id: res.data.id,
          name: res.data.name,
          alias: res.data.alias,
          avatarUrl: res.data.avatarUrl,
          personality: res.data.personality,
          lastSessionTime: new Date().toISOString(),
          hasSession: true
        }
        roles.value.unshift(tempRole)

        // 选择新角色
        await selectRole(tempRole)

        // 后台重新加载完整数据
        setTimeout(async () => {
          await loadRoles()
          // 重新选择该角色以确保数据完整
          const updatedRole = roles.value.find(r => r.id === res.data.id)
          if (updatedRole && currentRole.value?.id === res.data.id) {
            currentRole.value = updatedRole
          }
        }, 500)

        message.success('角色添加成功')
      }
    }

    // 关闭弹窗
    showAddRole.value = false

    // 重置表单和状态
    isEditMode.value = false
    editingRoleId.value = null
    newRole.value = {
      name: '',
      alias: '',
      gender: '',
      age: null,
      birthday: '',
      heightCm: null,
      avatarUrl: '',
      appearance: '',
      personality: '',
      worldview: '',
      backgroundStory: '',
      representColor: '',
      representAnimal: '',
      occupation: '',
      skills: '',
      preferences: '',
      voiceActor: '',
      toneStyle: '',
      affinityInitial: null,
      affinityFriendly: null,
      affinityRomantic: null,
      affinityLove: null,
      affinityMax: null,
      systemPrompt: ''
    }
  } catch (error) {
    console.error(isEditMode.value ? '更新角色失败:' : '添加角色失败:', error)
    message.error(isEditMode.value ? '更新角色失败，请重试' : '添加角色失败，请重试')
  }
}

const handleLogout = () => {
  showUserInfo.value = false
  userStore.logout()
  router.push('/login')
}

// 从设置弹窗退出登录
const handleLogoutFromSettings = () => {
  dialog.warning({
    title: '退出登录',
    content: '确定要退出登录吗？',
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: () => {
      showSettings.value = false
      userStore.logout()
      router.push('/login')
      message.success('已退出登录')
    }
  })
}

// 从设置弹窗打开编辑资料
const handleEditProfileFromSettings = () => {
  showSettings.value = false
  handleEditProfile()
}

// 格式化最后登录时间
const formatLastLogin = (time) => {
  if (!time) return '未知'
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

// 获取天气数据
const loadWeather = async () => {
  try {
    const response = await fetch('https://n26hexg9eg.re.qweatherapi.com/v7/weather/now?location=101040900&key=1af76b826c83469c8958b72b7af0280e')
    const data = await response.json()

    if (data.code === '200' && data.now) {
      weatherData.value = {
        temp: data.now.temp,
        text: data.now.text,
        icon: data.now.icon
      }
      console.log('天气数据加载成功:', weatherData.value)
    }
  } catch (error) {
    console.error('获取天气数据失败:', error)
  }
}

// 根据天气代码返回对应的emoji图标
const getWeatherIcon = (iconCode) => {
  const iconMap = {
    '100': '☀️',  // 晴
    '101': '🌤️',  // 多云
    '102': '⛅',  // 少云
    '103': '⛅',  // 晴间多云
    '104': '☁️',  // 阴
    '150': '🌤️',  // 晴（夜间）
    '151': '☁️',  // 多云（夜间）
    '152': '☁️',  // 少云（夜间）
    '153': '☁️',  // 晴间多云（夜间）
    '300': '🌦️',  // 阵雨
    '301': '🌧️',  // 强阵雨
    '302': '⛈️',  // 雷阵雨
    '303': '⛈️',  // 强雷阵雨
    '304': '⛈️',  // 雷阵雨伴有冰雹
    '305': '🌦️',  // 小雨
    '306': '🌧️',  // 中雨
    '307': '🌧️',  // 大雨
    '308': '🌧️',  // 极端降雨
    '309': '🌧️',  // 毛毛雨
    '310': '🌧️',  // 暴雨
    '311': '🌧️',  // 大暴雨
    '312': '🌧️',  // 特大暴雨
    '313': '🌧️',  // 冻雨
    '314': '🌧️',  // 小到中雨
    '315': '🌧️',  // 中到大雨
    '316': '🌧️',  // 大到暴雨
    '317': '🌧️',  // 暴雨到大暴雨
    '318': '🌧️',  // 大暴雨到特大暴雨
    '399': '🌧️',  // 雨
    '400': '🌨️',  // 小雪
    '401': '🌨️',  // 中雪
    '402': '❄️',  // 大雪
    '403': '❄️',  // 暴雪
    '404': '🌨️',  // 雨夹雪
    '405': '🌨️',  // 雨雪天气
    '406': '🌨️',  // 阵雨夹雪
    '407': '🌨️',  // 阵雪
    '408': '🌨️',  // 小到中雪
    '409': '🌨️',  // 中到大雪
    '410': '❄️',  // 大到暴雪
    '499': '❄️',  // 雪
    '500': '🌫️',  // 薄雾
    '501': '🌫️',  // 雾
    '502': '🌫️',  // 霾
    '503': '🌪️',  // 扬沙
    '504': '🌪️',  // 浮尘
    '507': '🌪️',  // 沙尘暴
    '508': '🌪️',  // 强沙尘暴
    '509': '🌫️',  // 浓雾
    '510': '🌫️',  // 强浓雾
    '511': '🌫️',  // 中度霾
    '512': '🌫️',  // 重度霾
    '513': '🌫️',  // 严重霾
    '514': '🌫️',  // 大雾
    '515': '🌫️',  // 特强浓雾
    '900': '🌡️',  // 热
    '901': '🥶',  // 冷
    '999': '❓'   // 未知
  }

  return iconMap[iconCode] || '🌤️'
}

// 获取全局背景样式（用于预览）
const getChatBackgroundStyle = () => {
  if (!settings.value.chatBackgroundUrl) return {}
  const opacity = settings.value.chatBackgroundOpacity / 100
  return {
    backgroundImage: `url(${getAvatarUrl(settings.value.chatBackgroundUrl)})`,
    backgroundSize: 'cover',
    backgroundPosition: 'center',
    opacity: opacity
  }
}

// 处理全局背景图上传
const handleChatBackgroundChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  if (!file.type.startsWith('image/')) {
    message.warning('请选择图片文件')
    return
  }

  if (file.size > 20 * 1024 * 1024) {
    message.warning('图片大小不能超过20MB')
    return
  }

  try {
    const formData = new FormData()
    formData.append('file', file)

    const res = await request.post('/upload/background', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (res.code === 0 && res.data) {
      settings.value.chatBackgroundUrl = res.data.relativePath
      console.log('全局背景图上传成功:', res.data)
      message.success('背景图上传成功')
    } else {
      message.error('上传失败: ' + (res.message || '未知错误'))
    }
  } catch (error) {
    console.error('背景图上传失败:', error)
    message.error('背景图上传失败，请重试')
  }
}

// 保存设置
const handleSaveSettings = async () => {
  try {
    const settingsData = {
      chatBackgroundUrl: settings.value.chatBackgroundUrl || null,
      chatBackgroundOpacity: settings.value.chatBackgroundOpacity,
      themeColor: settings.value.themeColor,
      inputOpacity: settings.value.inputOpacity,
      aiMessageOpacity: settings.value.aiMessageOpacity,
      userMessageOpacity: settings.value.userMessageOpacity
    }

    const res = await request.put('/auth/me', settingsData)
    if (res.code === 0) {
      message.success('设置保存成功')
      showSettings.value = false
      // 应用主题色
      applyThemeColor(settings.value.themeColor)
      // 应用全局背景
      applyChatBackground()
      // 应用透明度设置
      applyOpacitySettings()
      // 重新加载用户信息
      await loadUserInfo()
    } else {
      message.error(res.message || '保存失败')
    }
  } catch (error) {
    console.error('保存设置失败:', error)
    message.error('保存设置失败，请重试')
  }
}

// 应用主题色
const applyThemeColor = (color) => {
  document.documentElement.style.setProperty('--theme-color', color)
}

// 应用全局背景（除登录页外）
const applyChatBackground = () => {
  const appWrapper = document.querySelector('.app-wrapper')

  console.log('应用全局背景:', {
    appWrapper: !!appWrapper,
    chatBackgroundUrl: settings.value.chatBackgroundUrl,
    chatBackgroundOpacity: settings.value.chatBackgroundOpacity
  })

  if (!appWrapper) {
    console.error('找不到 .app-wrapper 元素')
    return
  }

  if (settings.value.chatBackgroundUrl) {
    const opacity = settings.value.chatBackgroundOpacity / 100
    const backgroundUrl = getAvatarUrl(settings.value.chatBackgroundUrl)

    console.log('设置背景图:', backgroundUrl, '背景透明度:', opacity)

    // 设置背景图
    appWrapper.style.backgroundImage = `url(${backgroundUrl})`
    appWrapper.style.backgroundSize = 'cover'
    appWrapper.style.backgroundPosition = 'center'
    appWrapper.style.backgroundAttachment = 'fixed'
    appWrapper.style.backgroundRepeat = 'no-repeat'

    // 不使用遮罩层，直接设置背景图的透明度
    // 移除旧的遮罩层
    const oldOverlay = appWrapper.querySelector('.global-background-overlay')
    if (oldOverlay) {
      oldOverlay.remove()
    }

    // 使用伪元素或者直接设置背景图的透明度
    // 这里我们使用一个背景容器来实现透明度效果
    let bgContainer = appWrapper.querySelector('.global-background-container')
    if (!bgContainer) {
      bgContainer = document.createElement('div')
      bgContainer.className = 'global-background-container'
      appWrapper.insertBefore(bgContainer, appWrapper.firstChild)
      console.log('创建背景容器')
    }

    bgContainer.style.cssText = `
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background-image: url(${backgroundUrl});
      background-size: cover;
      background-position: center;
      background-attachment: fixed;
      background-repeat: no-repeat;
      opacity: ${opacity};
      pointer-events: none;
      z-index: 0;
    `

    // 清除 appWrapper 上的背景图
    appWrapper.style.backgroundImage = ''

    console.log('背景应用成功，背景透明度:', opacity)
  } else {
    console.log('清除背景')
    // 清除背景
    appWrapper.style.backgroundImage = ''
    const bgContainer = appWrapper.querySelector('.global-background-container')
    if (bgContainer) {
      bgContainer.remove()
    }
    const overlay = appWrapper.querySelector('.global-background-overlay')
    if (overlay) {
      overlay.remove()
    }
  }
}

// 应用透明度设置
const applyOpacitySettings = () => {
  // 应用输入框透明度
  const inputOpacity = settings.value.inputOpacity / 100
  document.documentElement.style.setProperty('--input-opacity', inputOpacity)

  // 应用AI消息框透明度
  const aiMessageOpacity = settings.value.aiMessageOpacity / 100
  document.documentElement.style.setProperty('--ai-message-opacity', aiMessageOpacity)

  // 应用用户消息框透明度
  const userMessageOpacity = settings.value.userMessageOpacity / 100
  document.documentElement.style.setProperty('--user-message-opacity', userMessageOpacity)

  console.log('应用透明度设置:', {
    inputOpacity,
    aiMessageOpacity,
    userMessageOpacity
  })
}

// 加载用户设置
const loadUserSettings = async () => {
  if (userStore.userInfo) {
    settings.value = {
      chatBackgroundUrl: userStore.userInfo.chatBackgroundUrl || '',
      chatBackgroundOpacity: userStore.userInfo.chatBackgroundOpacity || 80,
      loginBackgroundUrl: userStore.userInfo.loginBackgroundUrl || '',
      loginBackgroundOpacity: userStore.userInfo.loginBackgroundOpacity || 80,
      themeColor: userStore.userInfo.themeColor || '#667eea',
      inputOpacity: userStore.userInfo.inputOpacity ?? 85,
      aiMessageOpacity: userStore.userInfo.aiMessageOpacity ?? 85,
      userMessageOpacity: userStore.userInfo.userMessageOpacity ?? 90
    }

    console.log('加载用户设置:', settings.value)

    // 应用设置
    applyThemeColor(settings.value.themeColor)
    applyOpacitySettings()

    // 等待DOM更新后再应用背景
    await nextTick()
    applyChatBackground()
  }
}

onMounted(async () => {
  await loadUserInfo()
  await loadUserSettings()
  await loadRoles()
  await loadWeather()

  // 每30分钟更新一次天气
  setInterval(loadWeather, 30 * 60 * 1000)
})
</script>

<style scoped>
.app-wrapper {
  display: flex;
  flex-direction: column;
  height: 100vh;
  position: relative;
}

/* 确保内容在背景之上 */
.top-navbar,
.chat-container {
  position: relative;
  z-index: 1;
}

.top-navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 50px;
  padding: 0 20px;
  background: rgba(255, 255, 255, 0.75);
  border-bottom: 1px solid rgba(224, 224, 224, 0.5);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.navbar-left {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 5px 10px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.user-info-dropdown {
  position: absolute;
  top: 65px;
  left: 0;
  width: 320px;
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  overflow: hidden;
}

.role-info-dropdown {
  position: absolute;
  top: 50px;
  left: 0;
  width: 300px;
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 100;
  overflow: hidden;
}

.ai-message .role-info-dropdown {
  left: 0;
}

.user-message .role-info-dropdown {
  right: 0;
  left: auto;
}

.user-info-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.role-info-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.dropdown-role-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #fff;
}

.role-details {
  flex: 1;
}

.role-display-name {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 4px;
}

.role-alias {
  font-size: 12px;
  opacity: 0.9;
}

.dropdown-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #fff;
}

.user-details {
  flex: 1;
}

.user-display-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.user-username {
  font-size: 13px;
  opacity: 0.9;
}

.user-info-body {
  padding: 16px 20px;
  background: #fafafa;
}

.role-info-body {
  padding: 12px 16px;
  background: #fafafa;
}

.role-info-footer {
  display: flex;
  padding: 12px 16px;
  background: #fff;
  border-top: 1px solid #e0e0e0;
}

.edit-role-btn {
  flex: 1;
  color: #667eea;
  border-color: #667eea;
}

.edit-role-btn:hover {
  background: #f0f4ff;
  border-color: #667eea;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #e8e8e8;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.info-value {
  font-size: 13px;
  color: #333;
}

.user-info-footer {
  display: flex;
  gap: 10px;
  padding: 16px 20px;
  background: #fff;
  border-top: 1px solid #e0e0e0;
}

.dropdown-btn {
  flex: 1;
  padding: 8px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.2s;
}

.dropdown-btn:hover {
  background: #f5f5f5;
  border-color: #667eea;
}

.logout-btn {
  color: #f56c6c;
  border-color: #f56c6c;
}

.logout-btn:hover {
  background: #fef0f0;
  border-color: #f56c6c;
}

.app-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.weather-widget {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
  transition: all 0.3s;
  cursor: pointer;
}

.weather-widget:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.weather-icon {
  font-size: 18px;
  line-height: 1;
}

.weather-temp {
  font-weight: 600;
  font-size: 14px;
}

.weather-text {
  font-size: 12px;
  opacity: 0.95;
}

.navbar-btn {
  padding: 6px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  background: #fff;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}

.navbar-btn:hover {
  background: #f5f5f5;
  border-color: #667eea;
}

.chat-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.sidebar {
  width: 260px;
  background: rgba(232, 232, 232, 0.7);
  display: flex;
  flex-direction: column;
  border-right: 1px solid rgba(208, 208, 208, 0.5);
}

.sidebar-header {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 50px;
  padding: 0 12px;
  background: rgba(216, 216, 216, 0.6);
  flex-shrink: 0;
}

.search-box {
  flex: 1;
}

.search-box input {
  width: 100%;
  height: 32px;
  padding: 0 12px;
  border: 1px solid #ccc;
  border-radius: 16px;
  outline: none;
  font-size: 13px;
  transition: border-color 0.2s;
}

.search-box input:focus {
  border-color: #667eea;
}

.add-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #667eea;
  color: #fff;
  border-radius: 50%;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
  flex-shrink: 0;
}

.add-btn:hover {
  background: #5568d3;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.6);
}

.chat-header {
  height: 50px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid rgba(224, 224, 224, 0.5);
  background: rgba(245, 245, 245, 0.5);
  flex-shrink: 0;
}

.role-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-actions button {
  padding: 5px 14px;
  border: 1px solid #ccc;
  border-radius: 4px;
  background: #fff;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
}

.header-actions button:hover {
  background: #f0f0f0;
  border-color: #667eea;
}

.message-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: transparent;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
  gap: 12px;
}

.user-message {
  flex-direction: row-reverse;
}

.msg-avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.msg-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  flex-shrink: 0;
  cursor: pointer;
}

.message-content {
  max-width: 60%;
}

.user-message .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.message-text {
  padding: 10px 15px;
  border-radius: 8px;
  background: rgba(255, 255, 255, var(--ai-message-opacity, 0.85));
  word-wrap: break-word;
  white-space: pre-wrap;
  line-height: 1.6;
  max-width: 600px;
  overflow-wrap: break-word;
}

.user-message .message-text {
  background: rgba(149, 236, 105, var(--user-message-opacity, 0.9));
}

.message-time {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
}

.typing {
  color: #999;
  font-style: italic;
}

.input-area {
  border-top: 1px solid #e0e0e0;
  background: rgba(255, 255, 255, var(--input-opacity, 0.85));
  padding: 0;
}

.input-container {
  display: flex;
  flex-direction: column;
}

.input-toolbar {
  display: flex;
  gap: 8px;
  padding: 10px 15px;
  border-bottom: 1px solid rgba(240, 240, 240, 0.5);
  background: rgba(250, 250, 250, var(--input-opacity, 0.85));
}

.toolbar-btn {
  border: none;
  background: none;
  cursor: pointer;
  font-size: 20px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.2s;
}

.toolbar-btn:hover {
  background: #e8e8e8;
}

.input-wrapper {
  position: relative;
  padding: 10px 15px;
  background: rgba(255, 255, 255, var(--input-opacity, 0.85));
}

.input-wrapper textarea {
  width: 100%;
  min-height: 80px;
  max-height: 150px;
  padding: 10px 80px 10px 10px;
  border: 1px solid rgba(224, 224, 224, 0.5);
  border-radius: 6px;
  resize: vertical;
  outline: none;
  font-family: inherit;
  font-size: 14px;
  line-height: 1.5;
  transition: border-color 0.2s;
  background: rgba(255, 255, 255, 0.5);
}

.input-wrapper textarea:focus {
  border-color: #667eea;
}

.send-btn {
  position: absolute;
  right: 25px;
  bottom: 20px;
  padding: 6px 20px;
  background: #667eea;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition: background 0.2s;
}

.send-btn:hover:not(:disabled) {
  background: #5568d3;
}

.send-btn:disabled {
  background: #d0d0d0;
  cursor: not-allowed;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.role-selector {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  width: 600px;
  max-height: 80vh;
  overflow-y: auto;
}

.role-selector h3 {
  margin-bottom: 20px;
}

.role-list {
  flex: 1;
  overflow-y: auto;
}

.role-item {
  display: flex;
  padding: 12px;
  cursor: pointer;
  border-bottom: 1px solid #d0d0d0;
  transition: background 0.2s;
  position: relative;
}

.role-item:hover {
  background: #d8d8d8;
}

.role-item.active {
  background: #c8c8c8;
}

.role-avatar {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  margin-right: 20px;
  object-fit: cover;
  flex-shrink: 0;
}

.role-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.role-name {
  font-size: 14px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.role-preview {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 150px;
  margin-bottom: 4px;
}

.role-time {
  font-size: 11px;
  color: #999;
  text-align: right;
  align-self: flex-end;
}

.role-card {
  padding: 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.role-card:hover {
  border-color: #07c160;
}

.role-card.active {
  border-color: #07c160;
  background: #f0f9ff;
}

.role-card-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  margin-bottom: 8px;
}

.role-card-name {
  font-weight: 500;
  margin-bottom: 4px;
}

.role-card-desc {
  font-size: 12px;
  color: #666;
}

/* Loading动画 */
.loading-dots {
  display: inline-block;
  margin-right: 5px;
}

.loading-dots span {
  animation: blink 1.4s infinite;
  animation-fill-mode: both;
}

.loading-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.loading-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes blink {
  0%, 80%, 100% {
    opacity: 0;
  }
  40% {
    opacity: 1;
  }
}

.typing {
  color: #999;
  font-style: italic;
}

/* 添加角色弹窗 */
.add-role-modal {
  background: #fff;
  border-radius: 12px;
  width: 680px;
  max-width: 90vw;
  max-height: 90vh;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
}

/* 编辑资料弹窗 */
.edit-profile-modal {
  background: #fff;
  border-radius: 12px;
  width: 600px;
  max-width: 90vw;
  max-height: 90vh;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  background: #fff;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.close-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #f5f5f5;
  border-radius: 50%;
  cursor: pointer;
  font-size: 18px;
  color: #909399;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  padding: 0;
  line-height: 1;
}

.close-btn:hover {
  background: #e8e8e8;
  color: #606266;
  transform: rotate(90deg);
}

.modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}

.form-section {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.form-section:last-child {
  border-bottom: none;
}

.section-title {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
}

.section-title::before {
  content: '';
  width: 4px;
  height: 16px;
  background: #667eea;
  margin-right: 8px;
  border-radius: 2px;
}

.form-group {
  margin-bottom: 28px;
  padding: 20px;
  background: #fafbfc;
  border-radius: 12px;
  border: 1px solid #e8eaed;
  transition: all 0.3s;
}

.form-group:hover {
  border-color: #d0d3d9;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.form-group:last-child {
  margin-bottom: 0;
}

.form-group label {
  display: block;
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  align-items: center;
  gap: 8px;
}

.form-group label::before {
  content: '';
  width: 4px;
  height: 16px;
  background: linear-gradient(135deg, var(--theme-color, #667eea) 0%, #764ba2 100%);
  border-radius: 2px;
}

.required {
  color: #f56c6c;
  margin-right: 4px;
}

.form-input,
.form-select,
.form-textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
  box-sizing: border-box;
  font-family: inherit;
}

.form-input:hover,
.form-select:hover,
.form-textarea:hover {
  border-color: #c0c4cc;
}

.form-input:focus,
.form-select:focus,
.form-textarea:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

.form-textarea {
  resize: vertical;
  line-height: 1.6;
}

.form-hint {
  margin-top: 8px;
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
  padding-left: 12px;
  border-left: 2px solid #e8eaed;
}

.avatar-upload-container {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-upload-actions {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.upload-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  align-self: flex-start;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.25);
}

.upload-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);
}

.upload-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.25);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 6px;
}

.form-row:last-child {
  margin-bottom: 0;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 32px;
  background: linear-gradient(180deg, #fafbfc 0%, #f5f7fa 100%);
  border-top: 1px solid #e8eaed;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.03);
}

.modal-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  min-width: 100px;
}

.cancel-btn {
  background: #fff;
  color: #606266;
  border: 1px solid #dcdfe6;
}

.cancel-btn:hover {
  background: #f5f7fa;
  border-color: #c0c4cc;
}

.primary-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.primary-btn:hover {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  transform: translateY(-1px);
}

.primary-btn:active {
  transform: translateY(0);
}

/* 设置弹窗 */
.settings-modal {
  background: #fff;
  border-radius: 12px;
  width: 900px;
  max-width: 90vw;
  max-height: 90vh;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
}

/* 设置容器 - 左右分栏 */
.settings-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 左侧分类导航 */
.settings-sidebar {
  width: 200px;
  background: linear-gradient(180deg, #ffffff 0%, #f8f9fb 100%);
  border-right: 1px solid #e8eaed;
  display: flex;
  flex-direction: column;
  padding: 24px 0;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.03);
}

.settings-tab {
  position: relative;
  padding: 16px 24px;
  margin: 4px 12px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 8px;
  font-weight: 500;
  display: flex;
  align-items: center;
}

.settings-tab::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 0;
  background: var(--theme-color, #667eea);
  border-radius: 0 2px 2px 0;
  transition: height 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.settings-tab:hover {
  background: rgba(102, 126, 234, 0.08);
  color: var(--theme-color, #667eea);
  transform: translateX(4px);
}

.settings-tab.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.12) 0%, rgba(118, 75, 162, 0.08) 100%);
  color: var(--theme-color, #667eea);
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.15);
}

.settings-tab.active::before {
  height: 24px;
}

/* 右侧设置内容 */
.settings-content {
  flex: 1;
  overflow-y: auto;
  background: #fff;
}

.settings-panel {
  padding: 24px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateX(10px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.settings-panel-section {
  /* 移除之前的边框和padding，因为现在是单独的面板 */
}

/* 设置面板内的操作按钮 */
.settings-actions {
  display: flex;
  gap: 16px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 2px solid #e8eaed;
  justify-content: flex-end;
}

.settings-action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.settings-action-btn .btn-icon {
  font-size: 18px;
  line-height: 1;
}

.settings-action-btn .btn-text {
  line-height: 1;
}

.settings-action-btn.cancel-btn {
  background: #fff;
  color: #606266;
  border: 2px solid #dcdfe6;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.settings-action-btn.cancel-btn:hover {
  background: #f5f7fa;
  border-color: #c0c4cc;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.settings-action-btn.save-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: 2px solid transparent;
}

.settings-action-btn.save-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.settings-action-btn:active {
  transform: translateY(0);
}

.background-upload-container {
  display: flex;
  align-items: flex-start;
  gap: 24px;
  margin-bottom: 16px;
}

.background-preview {
  width: 220px;
  height: 130px;
  border: 2px dashed #d0d3d9;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eaed 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  transition: all 0.3s;
  box-shadow: inset 0 2px 8px rgba(0, 0, 0, 0.05);
}

.background-preview:hover {
  border-color: var(--theme-color, #667eea);
  box-shadow: inset 0 2px 12px rgba(102, 126, 234, 0.1);
}

.preview-placeholder {
  color: #909399;
  font-size: 14px;
}

.background-upload-actions {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.clear-btn {
  background: linear-gradient(135deg, #f56c6c 0%, #ff8787 100%) !important;
  box-shadow: 0 2px 8px rgba(245, 108, 108, 0.3) !important;
}

.clear-btn:hover {
  box-shadow: 0 4px 16px rgba(245, 108, 108, 0.4) !important;
}

.opacity-control {
  margin-top: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e8eaed;
}

.opacity-control label {
  display: block;
  margin-bottom: 12px;
  font-size: 14px;
  color: #606266;
  font-weight: 600;
}

.opacity-slider {
  width: 100%;
  height: 8px;
  border-radius: 4px;
  background: linear-gradient(to right, #e8eaed 0%, var(--theme-color, #667eea) 100%);
  outline: none;
  -webkit-appearance: none;
  appearance: none;
  box-shadow: inset 0 1px 3px rgba(0, 0, 0, 0.1);
}

.opacity-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--theme-color, #667eea) 0%, #764ba2 100%);
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 3px solid #fff;
}

.opacity-slider::-webkit-slider-thumb:hover {
  transform: scale(1.3);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.5);
}

.opacity-slider::-moz-range-thumb {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--theme-color, #667eea) 0%, #764ba2 100%);
  cursor: pointer;
  border: 3px solid #fff;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.opacity-slider::-moz-range-thumb:hover {
  transform: scale(1.3);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.5);
}

.color-picker-container {
  display: flex;
  align-items: center;
  gap: 12px;
}

.color-picker {
  width: 60px;
  height: 40px;
  border: 2px solid #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.color-input {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
  font-family: 'Courier New', monospace;
}

.color-input:focus {
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

/* 系统设置样式 */
.account-info {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #e4e7ed;
}

.account-detail {
  display: flex;
  padding: 8px 0;
  border-bottom: 1px solid #ebeef5;
}

.account-detail:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.account-label {
  font-size: 13px;
  color: #909399;
  min-width: 80px;
  font-weight: 500;
}

.account-value {
  font-size: 13px;
  color: #303133;
  flex: 1;
}

.system-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.system-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  width: 100%;
}

.system-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.edit-profile-btn {
  border-color: #667eea;
  color: #667eea;
}

.edit-profile-btn:hover {
  background: #f0f4ff;
  border-color: #667eea;
}

.logout-btn {
  border-color: #f56c6c;
  color: #f56c6c;
}

.logout-btn:hover {
  background: #fef0f0;
  border-color: #f56c6c;
}

.btn-icon {
  font-size: 20px;
  line-height: 1;
}

.btn-text {
  font-weight: 500;
  flex: 1;
  text-align: left;
}

.version-info {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #e4e7ed;
}

.version-item {
  display: flex;
  padding: 6px 0;
}

.version-label {
  font-size: 13px;
  color: #909399;
  min-width: 80px;
}

.version-value {
  font-size: 13px;
  color: #606266;
  font-family: 'Courier New', monospace;
}

/* 全局CSS变量 */
:root {
  --input-opacity: 0.85;
  --ai-message-opacity: 0.85;
  --user-message-opacity: 0.9;
}
</style>
