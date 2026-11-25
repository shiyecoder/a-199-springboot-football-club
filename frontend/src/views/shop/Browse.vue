<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <div class="search-area">
        <el-input v-model="query.name" placeholder="商品名称" clearable style="width: 180px" @clear="loadData" />
        <el-select v-model="query.categoryId" placeholder="商品分类" clearable style="width: 180px" @change="loadData">
          <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        <el-button @click="query.name = ''; query.categoryId = null; query.pageNum = 1; loadData()"><el-icon><Refresh /></el-icon>重置</el-button>
        <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge">
          <el-button type="warning" @click="cartVisible = true"><el-icon><ShoppingCart /></el-icon>购物车</el-button>
        </el-badge>
      </div>
    </el-card>

    <!-- 商品列表 -->
    <div class="goods-grid">
      <el-card v-for="g in tableData" :key="g.id" shadow="hover" class="goods-card">
        <div class="goods-image">
          <el-image v-if="g.image" :src="'http://localhost:8082/files/' + g.image" fit="cover" style="width: 100%; height: 180px;" />
          <div v-else class="no-image"><el-icon :size="48"><Picture /></el-icon></div>
        </div>
        <div class="goods-info">
          <div class="goods-name">{{ g.name }}</div>
          <div class="goods-category">{{ g.categoryName }}</div>
          <div class="goods-price-row">
            <span class="goods-price">&yen;{{ g.price }}</span>
            <span v-if="g.memberPrice && userInfo.isMember === 1" class="member-price">会员价 &yen;{{ g.memberPrice }}</span>
          </div>
          <div class="goods-stock">库存: {{ g.stock }} | 已售: {{ g.sales || 0 }}</div>
          <div class="goods-actions">
            <el-button type="primary" size="small" :disabled="g.stock <= 0" @click="addToCart(g)">
              {{ g.stock > 0 ? '加入购物车' : '暂无库存' }}
            </el-button>
            <el-button size="small" @click="openGoodsDetail(g)">详情</el-button>
          </div>
        </div>
      </el-card>
    </div>
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :page-sizes="[12, 24, 48]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- ==================== 商品详情弹窗 ==================== -->
    <el-dialog v-model="goodsDetailVisible" :title="goodsDetailData.name" width="600px">
      <div class="gd-content">
        <div class="gd-image">
          <el-image v-if="goodsDetailData.image" :src="'http://localhost:8082/files/' + goodsDetailData.image" fit="contain" style="width:100%;max-height:300px" />
          <div v-else class="gd-no-img"><el-icon :size="64"><Picture /></el-icon></div>
        </div>
        <el-descriptions :column="2" border style="margin-top:16px">
          <el-descriptions-item label="商品名称">{{ goodsDetailData.name }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ goodsDetailData.categoryName }}</el-descriptions-item>
          <el-descriptions-item label="价格"><span style="color:#e6453c;font-weight:700">&yen;{{ goodsDetailData.price }}</span></el-descriptions-item>
          <el-descriptions-item label="会员价">{{ goodsDetailData.memberPrice ? '¥' + goodsDetailData.memberPrice : '-' }}</el-descriptions-item>
          <el-descriptions-item label="库存">{{ goodsDetailData.stock }}</el-descriptions-item>
          <el-descriptions-item label="已售">{{ goodsDetailData.sales || 0 }}</el-descriptions-item>
          <el-descriptions-item label="商品描述" :span="2">{{ goodsDetailData.description || '暂无描述' }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:16px;text-align:center">
          <el-button type="primary" :disabled="goodsDetailData.stock <= 0" @click="addToCart(goodsDetailData);goodsDetailVisible=false">
            {{ goodsDetailData.stock > 0 ? '加入购物车' : '暂无库存' }}
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- ==================== 购物车抽屉 ==================== -->
    <el-drawer v-model="cartVisible" title="" size="480px" :with-header="false">
      <div class="cart-drawer">
        <div class="cart-header">
          <h3><el-icon><ShoppingCart /></el-icon> 购物车 <span class="cart-count-tag">{{ cartCount }} 件</span></h3>
          <el-button v-if="cartItems.length" type="danger" link size="small" @click="clearCart">清空</el-button>
        </div>

        <div v-if="cartItems.length === 0" class="cart-empty">
          <el-icon :size="56" color="#dcdfe6"><ShoppingCart /></el-icon>
          <p>购物车是空的</p>
          <el-button type="primary" @click="cartVisible = false">去选购</el-button>
        </div>

        <div v-else class="cart-body">
          <div class="cart-items">
            <div v-for="(item, idx) in cartItems" :key="item.goodsId" class="cart-item">
              <div class="ci-image">
                <el-image v-if="item.image" :src="'http://localhost:8082/files/' + item.image" fit="cover" class="ci-img" />
                <div v-else class="ci-no-img"><el-icon :size="20"><Picture /></el-icon></div>
              </div>
              <div class="ci-info">
                <div class="ci-name">{{ item.name }}</div>
                <div class="ci-price">
                  <span class="ci-unit-price">&yen;{{ getItemPrice(item) }}</span>
                  <span v-if="userInfo.isMember === 1 && item.memberPrice" class="ci-member-tag">会员价</span>
                </div>
                <div class="ci-actions">
                  <div class="ci-quantity">
                    <button class="qty-btn" :disabled="item.quantity <= 1" @click="changeQty(idx, -1)">-</button>
                    <span class="qty-val">{{ item.quantity }}</span>
                    <button class="qty-btn" :disabled="item.quantity >= item.stock" @click="changeQty(idx, 1)">+</button>
                  </div>
                  <span class="ci-subtotal">&yen;{{ (getItemPrice(item) * item.quantity).toFixed(2) }}</span>
                </div>
              </div>
              <button class="ci-remove" @click="removeItem(idx)" title="移除"><el-icon><Close /></el-icon></button>
            </div>
          </div>

          <div class="cart-footer">
            <div class="cart-total-bar">
              <span>合计 <strong>{{ cartCount }}</strong> 件商品</span>
              <span class="cart-total-price">&yen;{{ cartTotal }}</span>
            </div>
            <el-button type="danger" size="large" class="checkout-btn" @click="openPaymentDialog">
              去结算
            </el-button>
          </div>
        </div>
      </div>
    </el-drawer>

    <!-- ==================== 支付弹窗 ==================== -->
    <el-dialog v-model="payVisible" title="" width="560px" :close-on-click-modal="false" :show-close="false" class="pay-dialog-wrapper">
      <div class="pay-dialog">
        <!-- 顶部标题栏 -->
        <div class="pay-header">
          <h3>确认订单</h3>
          <button class="pay-close" @click="payVisible = false"><el-icon><Close /></el-icon></button>
        </div>

        <!-- 订单商品列表 -->
        <div class="pay-items-section">
          <div class="pay-section-title">商品清单</div>
          <div class="pay-items">
            <div v-for="item in cartItems" :key="item.goodsId" class="pay-item">
              <div class="pi-image">
                <el-image v-if="item.image" :src="'http://localhost:8082/files/' + item.image" fit="cover" class="pi-img" />
                <div v-else class="pi-no-img"><el-icon><Picture /></el-icon></div>
              </div>
              <div class="pi-info">
                <span class="pi-name">{{ item.name }}</span>
                <span class="pi-qty">x{{ item.quantity }}</span>
              </div>
              <span class="pi-subtotal">&yen;{{ (getItemPrice(item) * item.quantity).toFixed(2) }}</span>
            </div>
          </div>
          <div class="pay-items-total">
            <span>共 {{ cartItems.reduce((s, i) => s + i.quantity, 0) }} 件</span>
            <span>合计 <strong class="pay-amount">&yen;{{ cartTotal }}</strong></span>
          </div>
        </div>

        <!-- 收货信息 -->
        <div class="pay-section">
          <div class="pay-section-title">收货信息</div>
          <el-form ref="orderFormRef" :model="orderForm" :rules="orderRules" label-width="70px" class="pay-form">
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="收货人" prop="receiver">
                  <el-input v-model="orderForm.receiver" placeholder="姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="orderForm.phone" placeholder="手机号码" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="地址" prop="address">
              <el-input v-model="orderForm.address" type="textarea" :rows="2" placeholder="详细收货地址" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="orderForm.remark" placeholder="选填，如特殊要求" />
            </el-form-item>
          </el-form>
        </div>

        <!-- 支付方式 -->
        <div class="pay-section">
          <div class="pay-section-title">支付方式</div>
          <div class="pay-method-card" :class="{ insufficient: balanceInsufficient }">
            <div class="pm-left">
              <el-icon :size="20" color="#e6a23c"><Wallet /></el-icon>
              <div>
                <div class="pm-name">余额支付</div>
                <div class="pm-balance">可用余额 &yen;{{ Number(currentBalance).toFixed(2) }}</div>
              </div>
            </div>
            <div class="pm-right">
              <el-icon v-if="!balanceInsufficient" color="#67c23a" :size="20"><CircleCheckFilled /></el-icon>
              <span v-else class="pm-warn">余额不足</span>
            </div>
          </div>
          <div v-if="!balanceInsufficient" class="pay-after-balance">
            支付后余额: &yen;{{ (currentBalance - parseFloat(cartTotal)).toFixed(2) }}
          </div>
          <div v-else class="pay-recharge-tip">
            <el-icon><WarningFilled /></el-icon> 余额不足，请先前往个人中心充值
          </div>
        </div>

        <!-- 支付密码 -->
        <div class="pay-section pay-pwd-section">
          <div v-if="!hasPayPwd" class="no-pay-pwd">
            <el-icon :size="16"><Lock /></el-icon>
            <span>您尚未设置支付密码，请先前往个人中心设置</span>
          </div>
          <div v-else class="pay-pwd-row">
            <label>支付密码</label>
            <el-input
              v-model="payPassword"
              type="password"
              placeholder="请输入6位支付密码"
              show-password
              class="pwd-input"
              @keyup.enter="handlePay"
            />
          </div>
        </div>
      </div>

      <template #footer>
        <div class="pay-footer">
          <div class="pay-footer-left">
            实付: <span class="pay-footer-amount">&yen;{{ cartTotal }}</span>
          </div>
          <div class="pay-footer-right">
            <el-button @click="payVisible = false">返回修改</el-button>
            <el-button
              type="danger"
              size="large"
              :loading="paying"
              :disabled="balanceInsufficient || !hasPayPwd || !payPassword"
              @click="handlePay"
              class="pay-confirm-btn"
            >
              {{ paying ? '支付处理中...' : '确认支付' }}
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- ==================== 支付成功弹窗 ==================== -->
    <el-dialog v-model="successVisible" title="" width="420px" :show-close="false" :close-on-click-modal="false" class="success-dialog-wrapper">
      <div class="pay-success">
        <div class="success-icon-wrap">
          <el-icon :size="56" color="#fff"><Check /></el-icon>
        </div>
        <h3>支付成功</h3>
        <p class="success-sub">您的订单已提交成功</p>
        <div class="success-details">
          <div class="sd-row">
            <span>订单编号</span>
            <span class="sd-val">{{ orderResult.orderNo }}</span>
          </div>
          <div class="sd-row">
            <span>支付金额</span>
            <span class="sd-val sd-amount">&yen;{{ orderResult.totalAmount }}</span>
          </div>
          <div class="sd-row">
            <span>支付方式</span>
            <span class="sd-val">余额支付</span>
          </div>
          <div class="sd-row">
            <span>剩余余额</span>
            <span class="sd-val">&yen;{{ Number(currentBalance).toFixed(2) }}</span>
          </div>
        </div>
        <div class="success-actions">
          <el-button @click="successVisible = false">继续购物</el-button>
          <el-button type="primary" @click="goOrders">查看订单</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../stores/user'
import request from '../../utils/request'

const router = useRouter()
const userStore = useUserStore()
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const CART_KEY = `cart_${userInfo.id}`

const loading = ref(false)
const paying = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryList = ref([])
const cartVisible = ref(false)
const payVisible = ref(false)
const successVisible = ref(false)
const orderFormRef = ref(null)
const payPassword = ref('')
const currentBalance = ref(0)
const hasPayPwd = ref(false)
const orderResult = ref({})
const goodsDetailVisible = ref(false)
const goodsDetailData = ref({})
const query = reactive({ pageNum: 1, pageSize: 12, name: '', categoryId: null })
const orderForm = reactive({ receiver: '', phone: '', address: '', remark: '' })

const cartItems = ref(JSON.parse(localStorage.getItem(CART_KEY) || '[]'))

watch(cartItems, (val) => {
  localStorage.setItem(CART_KEY, JSON.stringify(val))
}, { deep: true })

const orderRules = {
  receiver: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  address: [{ required: true, message: '请输入收货地址', trigger: 'blur' }]
}

const getItemPrice = (item) => userInfo.isMember === 1 && item.memberPrice ? item.memberPrice : item.price

const cartCount = computed(() => cartItems.value.reduce((s, i) => s + i.quantity, 0))

const cartTotal = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + getItemPrice(item) * item.quantity, 0).toFixed(2)
})

const balanceInsufficient = computed(() => currentBalance.value < parseFloat(cartTotal.value))

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/goods/page', { params: { ...query, status: 1 } })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const loadCategories = async () => {
  const res = await request.get('/goods/category/all')
  categoryList.value = res.data
}

const loadBalance = async () => {
  try {
    const res = await request.get(`/user/balance/${userInfo.id}`)
    currentBalance.value = res.data
    userStore.setBalance(res.data)
  } catch (e) { /* ignore */ }
}

const openGoodsDetail = (g) => {
  goodsDetailData.value = { ...g }
  goodsDetailVisible.value = true
}

const checkPayPassword = async () => {
  try {
    const res = await request.get(`/user/hasPayPassword/${userInfo.id}`)
    hasPayPwd.value = res.data
  } catch (e) { hasPayPwd.value = false }
}

const addToCart = (goods) => {
  const existing = cartItems.value.find(i => i.goodsId === goods.id)
  if (existing) {
    if (existing.quantity < goods.stock) { existing.quantity++; ElMessage.success('数量+1') }
    else ElMessage.warning('超出库存限制')
  } else {
    cartItems.value.push({
      goodsId: goods.id, name: goods.name, image: goods.image,
      price: goods.price, memberPrice: goods.memberPrice,
      stock: goods.stock, quantity: 1
    })
    ElMessage.success('已加入购物车')
  }
}

const changeQty = (idx, delta) => {
  const item = cartItems.value[idx]
  const nv = item.quantity + delta
  if (nv >= 1 && nv <= item.stock) item.quantity = nv
}

const removeItem = (idx) => { cartItems.value.splice(idx, 1) }

const clearCart = () => {
  ElMessageBox.confirm('确定清空购物车？', '提示', { type: 'warning' })
    .then(() => { cartItems.value = [] })
    .catch(() => {})
}

const openPaymentDialog = async () => {
  cartVisible.value = false
  payPassword.value = ''
  orderForm.receiver = userInfo.realName || ''
  orderForm.phone = userInfo.phone || ''
  orderForm.address = ''
  orderForm.remark = ''
  await Promise.all([loadBalance(), checkPayPassword()])
  payVisible.value = true
}

const handlePay = () => {
  orderFormRef.value.validate(async (valid) => {
    if (!valid) return
    if (!payPassword.value) { ElMessage.warning('请输入支付密码'); return }
    paying.value = true
    try {
      await new Promise(resolve => setTimeout(resolve, 800))
      const items = cartItems.value.map(item => {
        const unitPrice = getItemPrice(item)
        return {
          goodsId: item.goodsId, goodsName: item.name, goodsImage: item.image,
          price: unitPrice, quantity: item.quantity,
          subtotal: (unitPrice * item.quantity).toFixed(2)
        }
      })
      const res = await request.post('/orders', {
        userId: userInfo.id, totalAmount: cartTotal.value,
        receiver: orderForm.receiver, phone: orderForm.phone,
        address: orderForm.address, remark: orderForm.remark,
        payPassword: payPassword.value, items
      })
      orderResult.value = res.data || {}
      cartItems.value = []
      payVisible.value = false
      await loadBalance()
      successVisible.value = true
      loadData()
    } catch (e) { /* interceptor handles */ } finally { paying.value = false }
  })
}

const goOrders = () => {
  successVisible.value = false
  const isUser = userInfo.roleId === 3
  router.push(isUser ? '/u/orders' : '/shop/order')
}

onMounted(() => {
  loadData()
  loadCategories()
  loadBalance()
  checkPayPassword()
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 12px; }
.search-card :deep(.el-card__body) { padding: 16px; }
.search-area { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
.cart-badge { margin-left: auto; }
.goods-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 16px; }
.goods-card :deep(.el-card__body) { padding: 0; }
.goods-image { height: 180px; overflow: hidden; background: #f5f7fa; display: flex; align-items: center; justify-content: center; }
.no-image { color: #c0c4cc; }
.goods-info { padding: 12px; }
.goods-name { font-size: 15px; font-weight: 600; color: #e2e8f0; margin-bottom: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.goods-category { font-size: 12px; color: #94a3b8; margin-bottom: 8px; }
.goods-price-row { display: flex; align-items: baseline; gap: 8px; margin-bottom: 4px; }
.goods-price { font-size: 18px; font-weight: 700; color: #e6453c; }
.member-price { font-size: 12px; color: #e6a23c; }
.goods-stock { font-size: 12px; color: #909399; margin-bottom: 8px; }
.goods-actions { display: flex; gap: 8px; }
.gd-content { }
.gd-image { text-align: center; background: #f5f7fa; border-radius: 8px; padding: 16px; }
.gd-no-img { color: #c0c4cc; padding: 32px; }
.pagination-wrap { margin-top: 12px; display: flex; justify-content: flex-end; }

/* ===== 购物车抽屉 ===== */
.cart-drawer { display: flex; flex-direction: column; height: 100%; }
.cart-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 20px 16px; border-bottom: 1px solid #f0f0f0; }
.cart-header h3 { margin: 0; font-size: 18px; display: flex; align-items: center; gap: 8px; }
.cart-count-tag { font-size: 13px; font-weight: 400; color: #909399; }
.cart-empty { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 12px; color: #c0c4cc; }
.cart-empty p { margin: 0; font-size: 14px; }
.cart-body { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.cart-items { flex: 1; overflow-y: auto; padding: 12px 20px; }

.cart-item { display: flex; align-items: flex-start; gap: 12px; padding: 14px 0; border-bottom: 1px solid #f5f5f5; position: relative; }
.cart-item:last-child { border-bottom: none; }
.ci-image { width: 72px; height: 72px; flex-shrink: 0; border-radius: 8px; overflow: hidden; background: #f5f7fa; }
.ci-img { width: 100%; height: 100%; }
.ci-no-img { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; color: #dcdfe6; }
.ci-info { flex: 1; min-width: 0; }
.ci-name { font-size: 14px; font-weight: 500; color: #333; margin-bottom: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ci-price { display: flex; align-items: center; gap: 6px; margin-bottom: 8px; }
.ci-unit-price { font-size: 15px; font-weight: 600; color: #e6453c; }
.ci-member-tag { font-size: 10px; background: #fdf6ec; color: #e6a23c; padding: 1px 6px; border-radius: 3px; border: 1px solid #faecd8; }
.ci-actions { display: flex; justify-content: space-between; align-items: center; }
.ci-quantity { display: flex; align-items: center; border: 1px solid #e4e7ed; border-radius: 6px; overflow: hidden; }
.qty-btn { width: 28px; height: 28px; border: none; background: #fafafa; cursor: pointer; font-size: 14px; color: #333; display: flex; align-items: center; justify-content: center; transition: background 0.15s; }
.qty-btn:hover:not(:disabled) { background: #e9ecef; }
.qty-btn:disabled { color: #ccc; cursor: not-allowed; }
.qty-val { width: 36px; height: 28px; display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: 500; border-left: 1px solid #e4e7ed; border-right: 1px solid #e4e7ed; }
.ci-subtotal { font-size: 15px; font-weight: 600; color: #333; }
.ci-remove { position: absolute; top: 12px; right: 0; background: none; border: none; cursor: pointer; color: #c0c4cc; padding: 4px; border-radius: 50%; transition: all 0.15s; }
.ci-remove:hover { color: #f56c6c; background: #fef0f0; }

.cart-footer { padding: 16px 20px; border-top: 1px solid #f0f0f0; background: #fff; }
.cart-total-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.cart-total-bar span { font-size: 14px; color: #666; }
.cart-total-price { font-size: 22px; font-weight: 700; color: #e6453c; }
.checkout-btn { width: 100%; height: 44px; font-size: 16px; border-radius: 8px; }

/* ===== 支付弹窗 ===== */
.pay-dialog-wrapper :deep(.el-dialog__header) { display: none; }
.pay-dialog-wrapper :deep(.el-dialog__body) { padding: 0; }
.pay-dialog-wrapper :deep(.el-dialog__footer) { padding: 0; }
.pay-dialog-wrapper :deep(.el-dialog) { border-radius: 12px; overflow: hidden; }

.pay-dialog { max-height: 70vh; overflow-y: auto; }
.pay-header { display: flex; justify-content: space-between; align-items: center; padding: 18px 24px; background: linear-gradient(135deg, #1a4a6e, #2d6a4f); color: #fff; }
.pay-header h3 { margin: 0; font-size: 18px; }
.pay-close { background: none; border: none; color: rgba(255,255,255,0.7); cursor: pointer; padding: 4px; border-radius: 50%; transition: all 0.15s; }
.pay-close:hover { color: #fff; background: rgba(255,255,255,0.15); }

.pay-section { padding: 16px 24px; border-bottom: 1px solid #f5f5f5; }
.pay-section-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 12px; display: flex; align-items: center; gap: 6px; }
.pay-section-title::before { content: ''; width: 3px; height: 14px; background: #1a4a6e; border-radius: 2px; }
.pay-items-section { padding: 16px 24px; border-bottom: 1px solid #f5f5f5; }

.pay-items { max-height: 180px; overflow-y: auto; }
.pay-item { display: flex; align-items: center; gap: 10px; padding: 8px 0; }
.pay-item + .pay-item { border-top: 1px solid #fafafa; }
.pi-image { width: 44px; height: 44px; border-radius: 6px; overflow: hidden; background: #f5f7fa; flex-shrink: 0; }
.pi-img { width: 100%; height: 100%; }
.pi-no-img { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; color: #dcdfe6; font-size: 12px; }
.pi-info { flex: 1; display: flex; justify-content: space-between; min-width: 0; }
.pi-name { font-size: 13px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; }
.pi-qty { font-size: 13px; color: #909399; margin-left: 8px; flex-shrink: 0; }
.pi-subtotal { font-size: 14px; font-weight: 600; color: #333; flex-shrink: 0; }

.pay-items-total { display: flex; justify-content: space-between; align-items: center; padding-top: 12px; margin-top: 8px; border-top: 1px dashed #e4e7ed; font-size: 13px; color: #909399; }
.pay-amount { font-size: 20px; font-weight: 700; color: #e6453c; }

.pay-form { margin: 0; }
.pay-form :deep(.el-form-item) { margin-bottom: 12px; }

.pay-method-card { display: flex; justify-content: space-between; align-items: center; padding: 14px 16px; background: #f6ffed; border: 1px solid #d9f7be; border-radius: 8px; }
.pay-method-card.insufficient { background: #fff2f0; border-color: #ffccc7; }
.pm-left { display: flex; align-items: center; gap: 10px; }
.pm-name { font-size: 14px; font-weight: 500; color: #333; }
.pm-balance { font-size: 12px; color: #909399; margin-top: 2px; }
.pm-warn { font-size: 13px; color: #f56c6c; font-weight: 500; }
.pay-after-balance { font-size: 12px; color: #909399; margin-top: 8px; text-align: right; }
.pay-recharge-tip { margin-top: 8px; font-size: 13px; color: #f56c6c; display: flex; align-items: center; gap: 4px; }

.pay-pwd-section { border-bottom: none; }
.no-pay-pwd { display: flex; align-items: center; gap: 6px; color: #e6a23c; font-size: 13px; }
.pay-pwd-row { display: flex; align-items: center; gap: 12px; }
.pay-pwd-row label { font-size: 14px; color: #333; font-weight: 500; white-space: nowrap; }
.pwd-input { flex: 1; }

.pay-footer { display: flex; justify-content: space-between; align-items: center; padding: 16px 24px; background: #fafafa; border-top: 1px solid #f0f0f0; }
.pay-footer-left { font-size: 14px; color: #666; }
.pay-footer-amount { font-size: 22px; font-weight: 700; color: #e6453c; }
.pay-footer-right { display: flex; gap: 10px; }
.pay-confirm-btn { min-width: 140px; font-size: 15px; height: 40px; border-radius: 8px; }

/* ===== 支付成功弹窗 ===== */
.success-dialog-wrapper :deep(.el-dialog__header) { display: none; }
.success-dialog-wrapper :deep(.el-dialog__body) { padding: 0; }
.success-dialog-wrapper :deep(.el-dialog) { border-radius: 12px; overflow: hidden; }

.pay-success { text-align: center; padding: 32px 28px 24px; }
.success-icon-wrap { width: 80px; height: 80px; border-radius: 50%; background: linear-gradient(135deg, #52c41a, #73d13d); display: flex; align-items: center; justify-content: center; margin: 0 auto 16px; box-shadow: 0 4px 16px rgba(82, 196, 26, 0.3); }
.pay-success h3 { margin: 0 0 4px; font-size: 20px; color: #333; }
.success-sub { margin: 0 0 20px; font-size: 14px; color: #909399; }

.success-details { background: #fafafa; border-radius: 10px; padding: 16px 20px; text-align: left; margin-bottom: 20px; }
.sd-row { display: flex; justify-content: space-between; padding: 8px 0; font-size: 14px; color: #909399; }
.sd-row + .sd-row { border-top: 1px solid #f0f0f0; }
.sd-val { color: #333; font-weight: 500; }
.sd-amount { color: #e6453c; font-size: 16px; font-weight: 700; }

.success-actions { display: flex; gap: 12px; justify-content: center; }
.success-actions .el-button { min-width: 120px; }
</style>
