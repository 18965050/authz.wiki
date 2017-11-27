import React, { PropTypes } from 'react';
import { Modal, Form, Input, Radio, message, Spin } from 'antd';
import _ from 'lodash';
const FormItem = Form.Item;
const RadioButton = Radio.Button;
const RadioGroup = Radio.Group;
import {
  ROLE_KEY_SUPER,
  ROLE_TYPE_PRESET,
  ROLE_TYPE_NEWSET,
  ROLE_STATUS_ENABLE,
  ROLE_STATUS_DISABLE
} from './redux/constants';
import {
  validateRole
} from '../../api/role';

class RoleEditModal extends React.Component {
  static propTypes = {}

  shouldComponentUpdate(nextProps, nextState) {
    return this.props.edit !== nextProps.edit || this.props.form !== nextProps.form || this.props.loading !== nextProps.loading;
  }

  // 校验当前的产品名是否存在
  handleValidater = (attribute) => (rule, value, callBack) => {
    const tips = { 'key': 'KEY', 'name': '名称' }
    const promise = new Promise((resolve, reject) => {
      if (!value || value.trim().length === 0) {
        reject(new Error(`${tips[attribute]}不能为空。`));
      }
      const roleId = this.props.role.edit.roleId ? this.props.role.edit.roleId : null;
      validateRole({ data: { roleId: roleId, [attribute]: value } },
        (suc) => resolve(),
        (err) => reject(new Error(`抱歉，该${tips[attribute]}已被占用。`))
      );
    });
    promise.then(
      suc => callBack(),
      err => callBack(err)
    );
  };

  handleOk = (e) => {
    e.preventDefault();
    this.props.form.validateFieldsAndScroll((err, values) => {
      if (!err) {
        this.props.onRoleEditSubmit(values, () => {
          message.success(`提交成功`, 2.5);
          this.props.onRoleEditChange({ visible: false });
          this.props.onRoleSearchSubmit(this.props.search);
          this.props.form.resetFields();
        });
      } else {
        message.error(`表单错误，请核对！！！`, 2.5);
      }
    });
  }

  handleCancel = () => {
    this.props.onRoleEditChange({ visible: false });
    this.props.form.resetFields();
  }

  render() {
    const { getFieldDecorator } = this.props.form;

    const formItemLayout = {
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 },
      },
    };

    const { edit, loading } = this.props.role;
    return (

      <Modal
        title={edit.roleId ? "编辑角色" : "添加角色"}
        visible={ edit.visible }
        width={600}
        maskClosable={false}
        onCancel={this.handleCancel}
        onOk={e => this.handleOk(e)}
      >
        <Spin spinning={loading}>
          <Form onSubmit={this.handleOk}>
            <FormItem
              {...formItemLayout}
            >
              {getFieldDecorator('roleId', {
                initialValue: _.get(edit, ['roleId']),
              })(
                <Input type="hidden" name="roleId" />
              )}
            </FormItem>
            <FormItem
              {...formItemLayout}
              label="名称"
              hasFeedback
            >
              {getFieldDecorator('name', {
                initialValue: _.get(edit, ['name']),
                rules: [
                  { required: true, message: '名称必填' },
                  { max: 20, message: '名称至多为20个字符' },
                  { validator: this.handleValidater('name') },
                ],
              })(
                <Input />
              )}
            </FormItem>
            <FormItem
              {...formItemLayout}
              label='KEY'
              hasFeedback
            >
              {getFieldDecorator('key', {
                initialValue: _.get(edit, ['key']),
                rules: [
                  { required: true, message: 'KEY必填' },
                  { max: 20, message: 'KEY至多为20个字符' },
                  { validator: this.handleValidater('key') },
                ],
              })(
                <Input />
              )}
            </FormItem>
            <FormItem
              {...formItemLayout}
              label="类型"
            >
              {getFieldDecorator('type', { initialValue: _.get(edit, ['type']), })(
                <RadioGroup>
                  <RadioButton value={ROLE_TYPE_NEWSET}>自建</RadioButton>
                  <RadioButton value={ROLE_TYPE_PRESET} disabled={true}>内置</RadioButton>
                </RadioGroup>
              )}
            </FormItem>
            <FormItem
              {...formItemLayout}
              label="状态"
            >
              {getFieldDecorator('status', { initialValue: _.get(edit, ['status']), })(
                <RadioGroup>
                  <RadioButton value={ROLE_STATUS_ENABLE}>启用</RadioButton>
                  <RadioButton value={ROLE_STATUS_DISABLE}>停用</RadioButton>
                </RadioGroup>
              )}
            </FormItem>
            <FormItem
              {...formItemLayout}
              label='描述'
              hasFeedback
            >
              {getFieldDecorator('description', {
                initialValue: _.get(edit, ['description']),
                rules: [
                  { type: 'string', max: 200, message: `描述字符在200个以内` },
                ],
              })(
                <Input type="textarea" rows="6" />
              )}
            </FormItem>
          </Form>
        </Spin>
      </Modal>
    );
  }
}

const WrappedRoleEditForm = Form.create()(RoleEditModal);

export default WrappedRoleEditForm;
