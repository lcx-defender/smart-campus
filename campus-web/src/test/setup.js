import { config } from '@vue/test-utils'

config.global.stubs = {
  ElTag: {
    template: '<span class="el-tag"><slot /></span>'
  }
}
