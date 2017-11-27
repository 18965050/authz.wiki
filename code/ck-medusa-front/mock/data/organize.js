var list = [{
  organizeId: 1,
  name: '产品部',
  children: [{ organizeId: 11, name: '产品一部', users: [{ userId: 111, name: '苹果' }, { userId: 112, name: '香蕉' }] }]
}, {
  organizeId: 2,
  name: '研发部',
  children: [{ organizeId: 22, name: '研发二部', users: [{ userId: 222, name: '柠檬' }, { userId: 223, name: '橙子' }] }]
}, {
  organizeId: 3,
  name: '客服部',
  children: [{ organizeId: 33, name: '客服三部', users: [{ userId: 333, name: '西瓜' }, { userId: 334, name: '葡萄' }] }]
},];

exports.list = list;
