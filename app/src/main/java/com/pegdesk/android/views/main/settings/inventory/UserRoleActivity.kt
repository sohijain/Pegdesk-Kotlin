package com.pegdesk.android.views.main.settings.inventory

import android.os.Bundle
import android.view.View
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityUserRoleBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity


class UserRoleActivity : MyAppCompatActivity() {
    var currentSelectedRole:InventoryRole?=null
    private lateinit var binding: ActivityUserRoleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserRoleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.userRoleToolBar.toolbarTitle.text = getString(R.string.inventory_settings)
        val user = PegDeskApp.getLoggedInUser(this)
        validationforInventoryAccess(user?.inventoryAccess)
        PegLog.d(TAG, "Inventory Access " + user?.inventoryAccess)



        binding.userRoleToolBar.imgClose.setOnClickListener {
            finish()
        }

        binding.userRoleRg.setOnCheckedChangeListener { rg, id ->

            when (id) {
                R.id.manager_cb -> {

                    currentSelectedRole = InventoryRole.manager
                    PegDeskApp.setInventoryRole(this,currentSelectedRole!!)
                }
                R.id.full_fill_manager_cb -> {
                    currentSelectedRole = InventoryRole.fulfillmentMananger
                    PegDeskApp.setInventoryRole(this,currentSelectedRole!!)

                }

                R.id.super_visor_cb -> {
                    currentSelectedRole = InventoryRole.superVisor
                    PegDeskApp.setInventoryRole(this,currentSelectedRole!!)

                }
                R.id.approver_cb -> {
                    currentSelectedRole = InventoryRole.approver
                    PegDeskApp.setInventoryRole(this,currentSelectedRole!!)

                }
            }
        }

        val role  =PegDeskApp.getInventoryRole(this)

        when (role) {
            InventoryRole.approver ->{
                binding.approverCb.isChecked =true
            }

            InventoryRole.fulfillmentMananger ->{
                binding.fullFillManagerCb.isChecked =true
            }

            InventoryRole.superVisor ->{
                binding.superVisorCb.isChecked =true
            }
            InventoryRole.manager ->{
                binding.managerCb .isChecked =true
            }
            InventoryRole.blank ->{
               // manager_cb .isChecked =true
            }

        }

        binding.submitBtn.setOnClickListener {

            PegDeskApp.setInventoryRole(this, currentSelectedRole!!)
            finish()

        }

    }

    override fun initObservers() {

    }

    override fun onErrorCalled(it: ErrorModel?) {
    }

    private fun validationforInventoryAccess(inventoryAccess: ArrayList<String>?) {


        inventoryAccess.let {
            it?.forEach {
                PegLog.d(TAG, "UserRole$it")
                if (it.equals(InventoryRole.manager.rawValue)) {
                    binding.managerCb.visibility = View.VISIBLE

                }
                if (it.equals(InventoryRole.approver.rawValue)) {
                    binding.approverCb.visibility = View.VISIBLE

                }
                if (it.equals(InventoryRole.superVisor.rawValue)) {
                    binding.superVisorCb.visibility = View.VISIBLE
                }
                if (it.equals(InventoryRole.fulfillmentMananger.rawValue)) {
                    binding.fullFillManagerCb.visibility = View.VISIBLE
                }
            }
        }
        val inventoryAccessName = inventoryAccess?.firstOrNull()
        if (inventoryAccessName.equals(InventoryRole.manager.rawValue)) {
            binding.managerCb.isChecked = true
             currentSelectedRole = InventoryRole.manager

        } else if (inventoryAccessName.equals(InventoryRole.superVisor.rawValue)) {
            binding.superVisorCb.isChecked = true
             currentSelectedRole = InventoryRole.superVisor

        } else if (inventoryAccessName.equals(InventoryRole.fulfillmentMananger.rawValue)) {
            binding.fullFillManagerCb.isChecked = true
             currentSelectedRole = InventoryRole.fulfillmentMananger

        } else if (inventoryAccessName.equals(InventoryRole.approver.rawValue)) {
            binding.approverCb.isChecked = true
             currentSelectedRole = InventoryRole.approver

        }
    }
}