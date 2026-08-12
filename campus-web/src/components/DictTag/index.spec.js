import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import DictTag from './index.vue'

describe('DictTag', () => {
  it('renders configured label and class', () => {
    const wrapper = mount(DictTag, {
      props: { options: [{ value: 1, label: '正常', listClass: 'success' }], value: 1 }
    })
    expect(wrapper.text()).toContain('正常')
    expect(wrapper.find('.el-tag').exists()).toBe(true)
  })

  it('renders raw unknown values instead of blank content', () => {
    const wrapper = mount(DictTag, { props: { options: [], value: 9 } })
    expect(wrapper.text()).toContain('9')
  })
})
