// 文章表单组件（发布/编辑）
import { articleAPI } from '../js/api.js';

export default {
    name: 'ArticleForm',
    template: `
        <div class="form-group">
            <label>标题</label>
            <input 
                v-model="form.title" 
                type="text" 
                placeholder="请输入文章标题"
            >
        </div>
        <div class="form-group">
            <label>摘要</label>
            <input 
                v-model="form.summary" 
                type="text" 
                placeholder="请输入文章摘要（可选）"
            >
        </div>
        <div class="form-group">
            <label>内容</label>
            <textarea 
                v-model="form.content" 
                placeholder="请输入文章内容（可选）"
            ></textarea>
        </div>
        <div class="form-group">
            <label>标签</label>
            <div class="tag-input-row">
                <input
                    v-model="tagInput"
                    type="text"
                    placeholder="输入标签后回车"
                    @keyup.enter="addTag"
                >
                <button class="btn btn-small" type="button" @click="addTag">添加</button>
            </div>
            <div v-if="form.tags.length" class="tag-chip-list">
                <span
                    v-for="(tag, index) in form.tags"
                    :key="tag + index"
                    class="tag-chip"
                >
                    {{ tag }}
                    <button type="button" class="tag-remove" @click="removeTag(index)">×</button>
                </span>
            </div>
        </div>
        <div class="form-group">
            <label>图片</label>
            <input
                type="file"
                accept="image/*"
                multiple
                @change="handleImages"
            >
            <div v-if="imagePreviews.length" class="image-preview-grid">
                <img
                    v-for="(src, index) in imagePreviews"
                    :key="index"
                    :src="src"
                    class="image-preview"
                    alt="预览图片"
                >
            </div>
        </div>
        <button 
            class="btn btn-success" 
            style="width: 100%;" 
            @click="submit"
            :disabled="submitting"
        >
            {{ submitting ? '发布中...' : '发布文章' }}
        </button>
    `,
    data() {
        return {
            form: {
                title: '',
                summary: '',
                content: '',
                tags: []
            },
            submitting: false,
            images: [],
            imagePreviews: [],
            tagInput: ''
        };
    },
    methods: {
        addTag() {
            const value = this.tagInput.trim();
            if (!value) {
                return;
            }
            if (!this.form.tags.includes(value)) {
                this.form.tags.push(value);
            }
            this.tagInput = '';
        },
        removeTag(index) {
            this.form.tags.splice(index, 1);
        },
        async submit() {
            // 表单验证
            if (!this.form.title.trim()) {
                this.$emit('show-message', '请输入文章标题', 'error');
                return;
            }
            if (!this.form.content.trim() && this.images.length === 0) {
                this.$emit('show-message', '请输入内容或上传至少一张图片', 'error');
                return;
            }

            this.submitting = true;
            try {
                const formData = new FormData();
                formData.append('title', this.form.title.trim());
                if (this.form.summary.trim()) {
                    formData.append('summary', this.form.summary.trim());
                }
                if (this.form.content.trim()) {
                    formData.append('content', this.form.content.trim());
                }
                if (this.form.tags.length) {
                    formData.append('tags', this.form.tags.join(','));
                }
                this.images.forEach(file => {
                    formData.append('images', file);
                });

                await articleAPI.create(formData);
                this.$emit('show-message', '文章发布成功！', 'success');
                this.$emit('success');
                this.resetForm();
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            } finally {
                this.submitting = false;
            }
        },
        handleImages(event) {
            this.revokePreviews();
            const files = Array.from(event.target.files || []);
            this.images = files;
            this.imagePreviews = files.map(file => URL.createObjectURL(file));
        },
        revokePreviews() {
            this.imagePreviews.forEach(url => URL.revokeObjectURL(url));
            this.imagePreviews = [];
        },
        resetForm() {
            this.form = {
                title: '',
                summary: '',
                content: '',
                tags: []
            };
            this.images = [];
            this.revokePreviews();
            this.tagInput = '';
        }
    }
};
