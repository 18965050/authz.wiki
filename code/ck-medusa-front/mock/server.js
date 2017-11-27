var express = require('express');
var app = express();
var role = require('./data/role.json');
var orga = require('./data/organize')

app.get('/', function (req, res) {
  res.send('Hello World!');
});

app.get('/role/list', function (req, res) {
  const pageIndex = req.query.pageIndex || 1;
  res.type('json').json({ ret: 0, data: Object.assign({}, role.data, { currentPage: Number(pageIndex)}) });
});

app.get('/role/get', function (req, res) {
  const roleId = req.query.roleId || 1234561;
  res.type('json').json({ ret: 0, data: role.data.dataList.find(d => d.roleId === Number(roleId) )});
});

app.post('/role/add', function (req, res) {
  res.json({ ret: 0, data: { roleId: 123 } });
});

app.post('/role/edit', function (req, res) {
  res.type('json').json({ ret: 0, data: { roleId: req.query.roleId || 123, name: '测试', key: 'key', type: 1, status: 1 } });
});

app.post('/role/status', function (req, res) {
  res.json({ ret: 0, data: { roleId: 123 } });
});

app.get('/orgz/list', function (req, res) {
  res.type('json').json({ ret: 0, data: orga.list });
});

app.get('/role/:id/users', function (req, res) {
  console.log(req.params.id)
  res.type('json').json({ ret: 0, data: [111] });
});

app.post('/role/users/relate', function (req, res) {
  res.type('json').json({ ret: 0, data: [111] });
});


var server = app.listen(3000, function () {
  var host = server.address().address;
  var port = server.address().port;

  console.log('Example app listening at http://%s:%s', host, port);
});
