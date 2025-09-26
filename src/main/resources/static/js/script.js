document.addEventListener('DOMContentLoaded', () => {

    // --- 1. 获取所有需要操作的 HTML 元素 ---
    const userInput = document.getElementById('user-input');
    const sendBtn = document.getElementById('send-btn');
    const chatWindow = document.getElementById('chat-window');
    const processStatusList = document.getElementById('process-status-list');
    const personaDisplay = document.getElementById('persona-display');
    const resetBtn = document.getElementById('reset-btn');
    const saveConfigBtn = document.getElementById('save-config-btn');
    const processesInput = document.getElementById('processes-input');
    const personaTemplateInput = document.getElementById('persona-template-input');

    // --- 2. 定义核心功能函数 ---

    /**
     * 将消息添加到聊天窗口
     * @param {string} sender - 'user', 'bot', or 'error'
     * @param {string} text - The message content
     */
    const addMessageToChat = (sender, text) => {
        const messageDiv = document.createElement('div');
        const messageP = document.createElement('p');

        let senderClass = '';
        if (sender === 'user') senderClass = 'user-message';
        else if (sender === 'bot') senderClass = 'bot-message';
        else senderClass = 'error-message';

        messageDiv.className = `message ${senderClass}`;
        // 为了安全地显示HTML内容（如果需要），但这里我们只用textContent
        messageP.textContent = text;
        messageDiv.appendChild(messageP);
        chatWindow.appendChild(messageDiv);
        chatWindow.scrollTop = chatWindow.scrollHeight; // 自动滚动到底部
    };

    /**
     * 根据后端返回的状态，更新整个UI侧边栏
     * @param {object} state - The UI state object from the backend
     */
    const updateUiState = (state) => {
        // 更新流程状态列表
        processStatusList.innerHTML = ''; // 清空现有列表
        if (state.processStatus) {
            for (const [process, status] of Object.entries(state.processStatus)) {
                const li = document.createElement('li');
                const statusSpan = document.createElement('span');
                statusSpan.className = status === 'COMPLETED' ? 'status-completed' : 'status-pending';
                const textSpan = document.createElement('span');
                textSpan.textContent = process;
                li.appendChild(statusSpan);
                li.appendChild(textSpan);
                processStatusList.appendChild(li);
            }
        }

        // 更新人设预览
        personaDisplay.textContent = state.persona || '人设预览不可用。';
        // 更新人设模板输入框（仅在应用配置时）
        if (state.rawPersonaTemplate) {
            personaTemplateInput.value = state.rawPersonaTemplate;
        }
    };

    /**
     * 发送聊天消息
     */
    const sendMessage = async () => {
        const message = userInput.value.trim();
        if (!message) return;

        userInput.value = '';
        userInput.disabled = true;
        sendBtn.disabled = true;

        addMessageToChat('user', message);

        try {
            const response = await fetch('/api/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ message: message })
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || `HTTP error! Status: ${response.status}`);
            }

            const data = await response.json();
            addMessageToChat('bot', data.reply);
            updateUiState(data.uiState);

        } catch (error) {
            console.error('Fetch error:', error);
            addMessageToChat('error', `出错了: ${error.message}`);
        } finally {
            userInput.disabled = false;
            sendBtn.disabled = false;
            userInput.focus();
        }
    };

    /**
     * 保存工作流配置
     */
    const saveConfiguration = async () => {
        const processesText = processesInput.value.trim();
        const personaTemplate = personaTemplateInput.value.trim();
        const processes = processesText.split('\n').map(p => p.trim()).filter(p => p.length > 0);

        if (processes.length === 0) {
            alert('流程步骤不能为空！');
            return;
        }
        if (!personaTemplate.includes('{tasks}')) {
            if (!confirm('警告：人设模板中似乎没有包含 {tasks} 占位符，模型可能无法看到待办任务。要继续吗？')) {
                return;
            }
        }

        try {
            const response = await fetch('/api/configure', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ processes, personaTemplate })
            });

            if (!response.ok) throw new Error(`HTTP error! Status: ${response.status}`);

            const newState = await response.json();
            updateUiState(newState);
            chatWindow.innerHTML = ''; // 清空聊天
            addMessageToChat('bot', '配置已更新！可以开始对话了。');
            alert('工作流配置已成功应用！');

        } catch (error) {
            console.error('Config save error:', error);
            addMessageToChat('error', `保存配置失败: ${error.message}`);
        }
    };

    /**
     * 重置当前工作流的状态
     */
    const resetConversation = async () => {
        if (!confirm('确定要重置当前流程的状态和聊天记录吗？')) return;

        try {
            const response = await fetch('/api/reset', { method: 'POST' });
            if (!response.ok) throw new Error(`HTTP error! Status: ${response.status}`);

            const newState = await response.json();
            updateUiState(newState);
            chatWindow.innerHTML = ''; // 清空聊天
            addMessageToChat('bot', '状态已重置。请继续输入指令。');

        } catch (error) {
            console.error('Reset error:', error);
            addMessageToChat('error', `重置失败: ${error.message}`);
        }
    };

    // --- 3. 绑定所有事件监听器 ---

    // 检查所有元素是否存在，避免报错
    if (sendBtn) sendBtn.addEventListener('click', sendMessage);
    if (resetBtn) resetBtn.addEventListener('click', resetConversation);
    if (saveConfigBtn) saveConfigBtn.addEventListener('click', saveConfiguration);

    if (userInput) {
        userInput.addEventListener('keydown', (event) => {
            if (event.key === 'Enter' && !event.shiftKey) {
                event.preventDefault();
                sendMessage();
            }
        });
    }
});