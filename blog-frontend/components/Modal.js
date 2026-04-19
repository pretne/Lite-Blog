// 通用模态框组件
export default {
    name: 'Modal',
    template: `
        <div v-if="modelValue" class="modal active" @click.self="close">
            <div class="modal-content">
                <div class="modal-close" @click="close">&times;</div>
                <div class="modal-header">{{ title }}</div>
                <slot></slot>
            </div>
        </div>
    `,
    props: {
        modelValue: Boolean,
        title: String
    },
    emits: ['update:modelValue'],
    methods: {
        close() {
            this.$emit('update:modelValue', false);
        }
    }
};
