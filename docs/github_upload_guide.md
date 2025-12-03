# GitHub上传指南

## 📋 准备工作

本地Git仓库已初始化完成，代码已提交。现在需要创建GitHub仓库并推送代码。

## 🚀 上传步骤

### 方法一：通过GitHub网页创建仓库（推荐）

#### 1. 创建GitHub仓库

1. 访问 [GitHub](https://github.com)
2. 点击右上角的 `+` 号，选择 `New repository`
3. 填写仓库信息：
   - **Repository name**: `step-counter` 或 `StepCounterApp`
   - **Description**: `一款基于Android原生传感器的步数监测应用，采用Jetpack Compose构建现代化UI界面`
   - **Public/Private**: 选择 `Public`（公开）或 `Private`（私有）
   - **不要勾选** "Initialize this repository with a README"（因为本地已有）
4. 点击 `Create repository`

#### 2. 推送代码到GitHub

创建仓库后，GitHub会显示推送指令。在项目目录执行：

```bash
# 添加远程仓库（替换YOUR_USERNAME为你的GitHub用户名）
git remote add origin https://github.com/YOUR_USERNAME/step-counter.git

# 推送代码到main分支
git push -u origin main
```

如果遇到认证问题，可能需要使用Personal Access Token：

```bash
# 使用token认证（替换YOUR_TOKEN为你的GitHub Token）
git remote set-url origin https://YOUR_TOKEN@github.com/YOUR_USERNAME/step-counter.git
git push -u origin main
```

### 方法二：使用GitHub CLI（需要先安装gh）

```bash
# 安装GitHub CLI（macOS）
brew install gh

# 登录GitHub
gh auth login

# 创建仓库并推送
gh repo create step-counter --public --source=. --remote=origin --push
```

## 📝 推送后的操作

### 1. 验证推送成功

访问你的GitHub仓库页面，应该能看到：
- ✅ README.md 显示在首页
- ✅ 所有源代码文件
- ✅ docs目录下的文档
- ✅ LICENSE文件

### 2. 设置仓库描述和标签

在GitHub仓库页面：
1. 点击右上角的 `⚙️ Settings`
2. 在 `About` 部分添加：
   - **Description**: `一款基于Android原生传感器的步数监测应用`
   - **Website**: 如果有的话
   - **Topics**: `android`, `kotlin`, `jetpack-compose`, `step-counter`, `fitness`

### 3. 添加仓库徽章（可选）

在README.md中已经包含了徽章，推送后会自动显示。

### 4. 启用GitHub Pages（可选）

如果想展示文档：
1. 进入 `Settings` > `Pages`
2. 选择 `main` 分支的 `/docs` 目录
3. 点击 `Save`

## 🔄 后续更新代码

每次修改代码后，使用以下命令推送：

```bash
# 查看修改状态
git status

# 添加修改的文件
git add .

# 提交修改
git commit -m "描述你的修改内容"

# 推送到GitHub
git push
```

## 🌿 分支管理

### 创建开发分支

```bash
# 创建并切换到开发分支
git checkout -b develop

# 推送开发分支到GitHub
git push -u origin develop
```

### 合并分支

```bash
# 切换到main分支
git checkout main

# 合并develop分支
git merge develop

# 推送到GitHub
git push
```

## 🔐 配置SSH密钥（推荐）

使用SSH可以避免每次推送都输入密码：

### 1. 生成SSH密钥

```bash
# 生成新的SSH密钥
ssh-keygen -t ed25519 -C "your_email@example.com"

# 启动ssh-agent
eval "$(ssh-agent -s)"

# 添加SSH密钥
ssh-add ~/.ssh/id_ed25519
```

### 2. 添加SSH密钥到GitHub

```bash
# 复制公钥
cat ~/.ssh/id_ed25519.pub
```

然后：
1. 访问 GitHub > Settings > SSH and GPG keys
2. 点击 `New SSH key`
3. 粘贴公钥内容
4. 点击 `Add SSH key`

### 3. 修改远程仓库URL为SSH

```bash
# 修改为SSH URL
git remote set-url origin git@github.com:YOUR_USERNAME/step-counter.git

# 验证
git remote -v
```

## 📦 发布Release版本

### 1. 创建标签

```bash
# 创建标签
git tag -a v1.0 -m "Release version 1.0"

# 推送标签到GitHub
git push origin v1.0
```

### 2. 在GitHub创建Release

1. 访问仓库页面
2. 点击 `Releases` > `Create a new release`
3. 选择标签 `v1.0`
4. 填写Release标题和说明
5. 上传APK文件：`步数监测器_v1.0_debug.apk`
6. 点击 `Publish release`

## 🐛 常见问题

### 问题1：推送被拒绝

```bash
# 先拉取远程更改
git pull origin main --rebase

# 再推送
git push
```

### 问题2：认证失败

从2021年8月起，GitHub不再支持密码认证，需要使用：
- Personal Access Token
- SSH密钥

### 问题3：文件过大

如果有大文件（>100MB），需要使用Git LFS：

```bash
# 安装Git LFS
brew install git-lfs

# 初始化
git lfs install

# 追踪大文件
git lfs track "*.apk"

# 提交并推送
git add .gitattributes
git commit -m "Add Git LFS"
git push
```

## 📊 项目统计

推送成功后，可以在GitHub查看：
- 代码行数统计
- 提交历史
- 贡献者信息
- 代码频率图表

## 🎯 下一步

- [ ] 创建GitHub仓库
- [ ] 推送代码到GitHub
- [ ] 设置仓库描述和标签
- [ ] 创建第一个Release
- [ ] 邀请协作者（如果需要）
- [ ] 设置GitHub Actions（CI/CD）

## 📞 需要帮助？

如果遇到问题，可以：
1. 查看 [GitHub文档](https://docs.github.com)
2. 在项目中提交Issue
3. 联系项目维护者

---

**当前状态**: ✅ 本地Git仓库已准备就绪，等待推送到GitHub
