<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>安全文件上传</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 20px;
            background-color: #f5f5f5;
        }
        .container {
            max-width: 800px;
            margin: 0 auto;
            background-color: white;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        h1 {
            color: #333;
            text-align: center;
            margin-bottom: 30px;
        }
        .upload-section {
            margin-bottom: 30px;
            padding: 20px;
            border: 2px dashed #ddd;
            border-radius: 8px;
            text-align: center;
        }
        .upload-section.dragover {
            border-color: #007bff;
            background-color: #f8f9fa;
        }
        .file-input {
            margin: 15px 0;
        }
        .btn {
            background-color: #007bff;
            color: white;
            padding: 10px 20px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-size: 16px;
        }
        .btn:hover {
            background-color: #0056b3;
        }
        .btn:disabled {
            background-color: #6c757d;
            cursor: not-allowed;
        }
        .result {
            margin-top: 20px;
            padding: 15px;
            border-radius: 4px;
            display: none;
        }
        .result.success {
            background-color: #d4edda;
            border: 1px solid #c3e6cb;
            color: #155724;
        }
        .result.error {
            background-color: #f8d7da;
            border: 1px solid #f5c6cb;
            color: #721c24;
        }
        .file-info {
            margin-top: 15px;
            padding: 10px;
            background-color: #f8f9fa;
            border-radius: 4px;
            text-align: left;
        }
        .progress-bar {
            width: 100%;
            height: 20px;
            background-color: #e9ecef;
            border-radius: 10px;
            overflow: hidden;
            margin: 10px 0;
            display: none;
        }
        .progress-fill {
            height: 100%;
            background-color: #007bff;
            width: 0%;
            transition: width 0.3s ease;
        }
        .security-info {
            background-color: #fff3cd;
            border: 1px solid #ffeaa7;
            padding: 15px;
            border-radius: 4px;
            margin: 20px 0;
        }
        .security-info h3 {
            margin-top: 0;
            color: #856404;
        }
        .security-info ul {
            margin: 10px 0;
            padding-left: 20px;
        }
        .security-info li {
            margin: 5px 0;
            color: #856404;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>🔒 安全文件上传系统</h1>
        
        <div class="security-info">
            <h3>🛡️ 安全特性</h3>
            <ul>
                <li>文件类型白名单验证</li>
                <li>文件大小限制（默认10MB）</li>
                <li>安全文件名生成（防冲突）</li>
                <li>按日期自动分类存储</li>
                <li>详细的上传日志记录</li>
                <li>支持批量上传</li>
            </ul>
        </div>

        <div class="upload-section" id="dropZone">
            <h3>📁 选择文件上传</h3>
            <p>拖拽文件到这里或点击选择文件</p>
            
            <input type="file" id="fileInput" class="file-input" multiple accept=".jpg,.jpeg,.png,.gif,.pdf,.txt">
            
            <div>
                <label for="folderInput">文件夹（可选）：</label>
                <input type="text" id="folderInput" placeholder="例如：documents/2024">
            </div>
            
            <button id="uploadBtn" class="btn">开始上传</button>
            
            <div class="progress-bar" id="progressBar">
                <div class="progress-fill" id="progressFill"></div>
            </div>
        </div>

        <div class="result" id="result"></div>
        
        <div class="file-info" id="fileInfo" style="display: none;">
            <h3>📄 上传详情</h3>
            <div id="fileDetails"></div>
        </div>
    </div>

    <script>
        const dropZone = document.getElementById('dropZone');
        const fileInput = document.getElementById('fileInput');
        const uploadBtn = document.getElementById('uploadBtn');
        const progressBar = document.getElementById('progressBar');
        const progressFill = document.getElementById('progressFill');
        const resultDiv = document.getElementById('result');
        const fileInfoDiv = document.getElementById('fileInfo');
        const fileDetails = document.getElementById('fileDetails');
        const folderInput = document.getElementById('folderInput');

        // 拖拽事件处理
        ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
            dropZone.addEventListener(eventName, preventDefaults, false);
        });

        function preventDefaults(e) {
            e.preventDefault();
            e.stopPropagation();
        }

        ['dragenter', 'dragover'].forEach(eventName => {
            dropZone.addEventListener(eventName, highlight, false);
        });

        ['dragleave', 'drop'].forEach(eventName => {
            dropZone.addEventListener(eventName, unhighlight, false);
        });

        function highlight() {
            dropZone.classList.add('dragover');
        }

        function unhighlight() {
            dropZone.classList.remove('dragover');
        }

        dropZone.addEventListener('drop', handleDrop, false);

        function handleDrop(e) {
            const dt = e.dataTransfer;
            const files = dt.files;
            fileInput.files = files;
            showSelectedFiles(files);
        }

        fileInput.addEventListener('change', function() {
            showSelectedFiles(this.files);
        });

        function showSelectedFiles(files) {
            if (files.length > 0) {
                let fileList = '<h4>已选择的文件：</h4><ul>';
                for (let i = 0; i < files.length; i++) {
                    fileList += `<li>${files[i].name} (${formatFileSize(files[i].size)})</li>`;
                }
                fileList += '</ul>';
                resultDiv.innerHTML = fileList;
                resultDiv.className = 'result';
                resultDiv.style.display = 'block';
            }
        }

        uploadBtn.addEventListener('click', uploadFiles);

        async function uploadFiles() {
            const files = fileInput.files;
            if (files.length === 0) {
                showMessage('请先选择文件', 'error');
                return;
            }

            uploadBtn.disabled = true;
            progressBar.style.display = 'block';
            progressFill.style.width = '0%';

            const formData = new FormData();
            for (let i = 0; i < files.length; i++) {
                formData.append('files', files[i]);
            }
            
            const folder = folderInput.value.trim();
            if (folder) {
                formData.append('folder', folder);
            }

            try {
                const response = await fetch('/auth-amgt/api/files/upload/batch', {
                    method: 'POST',
                    body: formData
                });

                const result = await response.json();
                
                if (result.success) {
                    showMessage(result.message, 'success');
                    showFileInfo(result.data, result.summary);
                } else {
                    showMessage(result.message, 'error');
                }
            } catch (error) {
                showMessage('上传失败：' + error.message, 'error');
            } finally {
                uploadBtn.disabled = false;
                progressBar.style.display = 'none';
            }
        }

        function showMessage(message, type) {
            resultDiv.innerHTML = message;
            resultDiv.className = `result ${type}`;
            resultDiv.style.display = 'block';
        }

        function showFileInfo(data, summary) {
            let html = `<p><strong>上传统计：</strong> 总计${summary.total}个文件，成功${summary.success}个，失败${summary.failed}个</p>`;
            
            html += '<h4>成功上传的文件：</h4><ul>';
            for (const [filename, info] of Object.entries(data)) {
                if (typeof info === 'object' && info.url) {
                    html += `<li>
                        <strong>${filename}</strong><br>
                        文件名：${info.fileName}<br>
                        大小：${formatFileSize(info.size)}<br>
                        类型：${info.contentType}<br>
                        上传时间：${new Date(info.uploadTime).toLocaleString()}<br>
                        <a href="${info.url}" target="_blank">查看文件</a>
                    </li>`;
                }
            }
            html += '</ul>';

            fileDetails.innerHTML = html;
            fileInfoDiv.style.display = 'block';
        }

        function formatFileSize(bytes) {
            if (bytes === 0) return '0 Bytes';
            const k = 1024;
            const sizes = ['Bytes', 'KB', 'MB', 'GB'];
            const i = Math.floor(Math.log(bytes) / Math.log(k));
            return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
        }
    </script>
</body>
</html>